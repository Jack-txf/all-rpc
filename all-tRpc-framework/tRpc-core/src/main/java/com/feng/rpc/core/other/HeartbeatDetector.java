package com.feng.rpc.core.other;

import com.feng.rpc.core.NettyBootstrapInitializer;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.discovery.Registry;
import com.feng.rpc.core.enumeration.RequestType;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.serialize.SerializerFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 服务消费者：感知哪些服务提供者的连接状态是正常的，哪些是不正常的
 * @Description: 心跳检测
 * @Author: txf
 * @Date: 2025/3/2
 */
@Slf4j
public class HeartbeatDetector {
    public static void detectHeartbeat(String ServiceName) {
        // 1、从注册中心拉取服务列表并建立连接
        Registry registry = TrpcBootstrap.getInstance().getConfiguration().getRegistryConfig().getRegistry();
        List<InetSocketAddress> addresses = registry.lookup(
                ServiceName, // 接口名
                TrpcBootstrap.getInstance().getConfiguration().getGroup() // 分组信息
        );
        // 将连接进行缓存
        for (InetSocketAddress address : addresses) {
            try {
                if (!TrpcBootstrap.CHANNEL_CACHE.containsKey(address)) { // 如果这个地址不在缓存中，则进行连接
                    Channel channel = NettyBootstrapInitializer.getBootstrap().connect(address).sync().channel();
                    TrpcBootstrap.CHANNEL_CACHE.put(address, channel);
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        // 3、任务，定期发送消息 (开启一个子线程)
        Thread thread = new Thread(() ->
                new Timer().scheduleAtFixedRate(new MyTimerTask(), 0, 2000)
                , "txfRpc-HeartbeatDetector-thread");
        thread.setDaemon(true); // 设置为守护线程
        thread.start();
    }

    // 定时任务
    private static class MyTimerTask extends TimerTask {
        @Override
        public void run() {
            // 将响应时长的map清空
            TrpcBootstrap.ANSWER_TIME_CHANNEL_CACHE.clear();
            // 遍历所有的channel
            Map<InetSocketAddress, Channel> cache = TrpcBootstrap.CHANNEL_CACHE;
            for (Map.Entry<InetSocketAddress, Channel> entry : cache.entrySet()) {
                // 定义一个重试的次数
                int tryTimes = 3;
                while (tryTimes > 0) {
                    // 通过心跳检测处理每一个channel
                    Channel channel = entry.getValue();
                    long start = System.currentTimeMillis();
                    // 构建一个心跳请求
                    TrpcRequest trpcRequest = TrpcRequest.builder()
                            .requestId(TrpcBootstrap.getInstance().getConfiguration().getIdGenerator().getId())
                            .compressType(CompressFactory.getCompressor(TrpcBootstrap.getInstance()
                                    .getConfiguration().getCompressType()).getCode())
                            .requestType(RequestType.HEART_BEAT.getId())
                            .serializeType(SerializerFactory.getSerializer(TrpcBootstrap.getInstance()
                                    .getConfiguration().getSerializeType()).getCode())
                            .timeStamp(start)
                            .build();
                    // 4、写出报文
                    CompletableFuture<Object> completableFuture = new CompletableFuture<>();
                    // 将 completableFuture 暴露出去
                    TrpcBootstrap.PENDING_REQUEST.put(trpcRequest.getRequestId(), completableFuture);
                    channel.writeAndFlush(trpcRequest).addListener((ChannelFutureListener) promise -> {
                        if (!promise.isSuccess()) {
                            completableFuture.completeExceptionally(promise.cause());
                        }
                    });
                    long endTime;
                    try {
                        // 阻塞方法，get()方法如果得不到结果，就会一直阻塞
                        // 我们想不一直阻塞可以添加参数
                        completableFuture.get(1, TimeUnit.SECONDS);
                        endTime = System.currentTimeMillis();
                    } catch (InterruptedException | ExecutionException | TimeoutException e) {
                        // 一旦发生问题，需要优先重试
                        tryTimes --;
                        log.error("和地址为【{}】的主机连接发生异常.正在进行第【{}】次重试......",
                                channel.remoteAddress(), 3 - tryTimes);
                        // 将重试的机会用尽，将失效的地址移出服务列表
                        if(tryTimes == 0){
                            TrpcBootstrap.CHANNEL_CACHE.remove(entry.getKey());
                        }
                        // 尝试等到一段时间后重试
                        try {
                            Thread.sleep(10*(new Random().nextInt(5)));
                        } catch (InterruptedException ex) {
                            throw new RuntimeException(ex);
                        }
                        continue;
                    }
                    Long time = endTime - start;
                    // 使用treemap进行缓存
                    TrpcBootstrap.ANSWER_TIME_CHANNEL_CACHE.put(time, channel);
                    log.info("和[{}]服务器的响应时间是[{}].", entry.getKey(), time);
                    break;
                }
            }
            //log.info("-----------------------响应时间的treemap----------------------");
            //for (Map.Entry<Long, Channel> entry : TrpcBootstrap.ANSWER_TIME_CHANNEL_CACHE.entrySet()) {
            //    if (log.isInfoEnabled()) {
            //        log.info("[{}]--->channelId:[{}]", entry.getKey(), entry.getValue().id());
            //    }
            //}
        }
    }

}
