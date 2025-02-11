package com.feng.rpc.core.proxy.handler;

import com.feng.rpc.common.annotation.TryTimes;
import com.feng.rpc.common.exception.NettyChannelException;
import com.feng.rpc.common.exception.NetworkException;
import com.feng.rpc.core.NettyBootstrapInitializer;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.discovery.Registry;
import com.feng.rpc.core.enumeration.RequestType;
import com.feng.rpc.core.protocol.RequestPayload;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.serialize.SerializerFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
public class ProxyConsumerInvocationHandler implements InvocationHandler {
    // 此处需要一个注册中心，和一个接口
    private final Registry registry;
    private final Class<?> interfaceRef;
    private String group;

    public ProxyConsumerInvocationHandler(Registry registry, Class<?> interfaceRef,String group) {
        this.registry = registry;
        this.interfaceRef = interfaceRef;
        this.group = group;
    }

    // 生成的代理类，代理类调用接口方法，就会走这里了,见jdk动态代理
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 从接口中获取判断是否需要重试
        TryTimes tryTimesAnnotation = method.getAnnotation(TryTimes.class);
        // 默认值0,代表不重试
        int tryTimes = 0;
        int intervalTime = 0;
        if (tryTimesAnnotation != null) {
            tryTimes = tryTimesAnnotation.tryTimes();
            intervalTime = tryTimesAnnotation.intervalTime();
        }

        // 1. 封装请求-------------- 构建请求的报文
        RequestPayload requestPayload = RequestPayload.builder()
                .interfaceName(interfaceRef.getName())
                .methodName(method.getName())
                .parametersType(method.getParameterTypes())
                .parametersValue(args)
                .returnType(method.getReturnType())
                .build();
        // 创建一个请求
        TrpcRequest trpcRequest = TrpcRequest.builder()
                .requestId(TrpcBootstrap.getInstance().getConfiguration().getIdGenerator().getId())
                .compressType(CompressFactory.getCompressor(TrpcBootstrap.getInstance().getConfiguration().getCompressType()).getCode())
                .requestType(RequestType.REQUEST.getId())
                .serializeType(SerializerFactory.getSerializer(TrpcBootstrap.getInstance().getConfiguration().getSerializeType()).getCode())
                .timeStamp(System.currentTimeMillis())
                .requestPayload(requestPayload)
                .build();
        // 2、将请求存入本地线程，需要在合适的时候remove
        TrpcBootstrap.REQUEST_THREAD_LOCAL.set(trpcRequest);

        //TODO 3.发现服务，从注册中心拉取一个服务 ------- 负载均衡、熔断
        // InetSocketAddress address = TrpcBootstrap.getInstance()
        //         .getConfiguration().getLoadBalancer().selectServiceAddress(interfaceRef.getName(),group);
        InetSocketAddress address = registry.lookup(interfaceRef.getName(), group).get(0);
        if (log.isInfoEnabled()) {
            log.info("服务调用方，发现了服务【{}】的可用主机【{}】.",
                    interfaceRef.getName(), address);
        }
        // 4.使用netty连接请求
        // 使用netty连接服务器，发送 调用的 服务的名字+方法名字+参数列表，得到结果
        // 定义线程池，EventLoopGroup
        // q：整个连接过程放在这里行不行，也就意味着每次调用都会产生一个新的netty连接。如何缓存我们的连接
        // 也就意味着，每次在此处建立一个新的连接是不合适的
        // 解决方案？缓存channel，尝试从缓存中获取channel，如果未获取，则创建新的连接，并进行缓存
        Channel channel = getAvailableChannel(address);
        if (log.isInfoEnabled()) {
            log.info("获取了和【{}】建立的连接通道,准备发送数据.", address);
        }

        // TODO 5.发送请求，得到结果 --- 同步
        Object res = null;
        ChannelFuture syncFuture = channel.writeAndFlush(trpcRequest).await();
        if(syncFuture.isDone()){
           res = syncFuture.getNow();
           log.info("【-----------------响应结果！！！！】 {}", res);
        } else if( !syncFuture.isSuccess() ){
           // 需要捕获异常,可以捕获异步任务中的异常
           Throwable cause = syncFuture.cause();
           throw new RuntimeException(cause);
        }

        // 6.发送请求，得到结果 --- 异步
        // CompletableFuture<Object> completableFuture = new CompletableFuture<>();
        // TrpcBootstrap.PENDING_REQUEST.put(trpcRequest.getRequestId(), completableFuture);
        // // 这里 writeAndFlush 写出一个请求，这个请求的实例就会进入pipeline执行出站的一系列操作
        // // 我们可以想象得到，第一个出站程序一定是将 trpcRequest --> 二进制的报文 【请求编码器】
        // channel.writeAndFlush(trpcRequest).addListener((ChannelFutureListener) promise -> {
        //     // 当前的promise将来返回的结果是什么，writeAndFlush的返回结果
        //     // 一旦数据被写出去，这个promise也就结束了
        //     // 但是我们想要的是什么？  服务端给我们的返回值，所以这里处理completableFuture是有问题的
        //     // 是不是应该将 completableFuture 挂起并且暴露，并且在得到服务提供方的响应的时候调用complete方法
        //     //                    if(promise.isDone()){
        //     //                        completableFuture.complete(promise.getNow());
        //     //                    }
        //     // 只需要处理以下异常就行了
        //     if (!promise.isSuccess()) {
        //         completableFuture.completeExceptionally(promise.cause());
        //     }
        // });
        //==============================
        // 7、清理threadLocal
        TrpcBootstrap.REQUEST_THREAD_LOCAL.remove();

        return res;
    }

    private Channel getAvailableChannel(InetSocketAddress address) {
        // 1、尝试从缓存中获取
        Channel channel = TrpcBootstrap.CHANNEL_CACHE.get(address);
        // 2、拿不到就去建立连接
        if (channel == null) {
            String hostAddress = address.getAddress().getHostAddress();
            int port = address.getPort();
            System.out.println(hostAddress + ":" + port);

            // await 方法会阻塞，会等待连接成功在返回，netty还提供了异步处理的逻辑
            // sync和await都是阻塞当前线程，获取返回值（连接的过程是异步的，发生数据的过程是异步的）
            // 如果发生了异常，sync会主动在主线程抛出异常，await不会，异常在子线程中处理需要使用future中处理
            //                    channel = NettyBootstrapInitializer.getBootstrap()
            //                        .connect(address).await().channel();

            // 使用addListener执行的异步操作
            CompletableFuture<Channel> channelFuture = new CompletableFuture<>();
            // NettyBootstrapInitializer.getBootstrap().connect(address).addListener(
            NettyBootstrapInitializer.getBootstrap().connect(hostAddress, port).addListener(
                    (ChannelFutureListener) promise -> {
                        System.out.println("【promise】" + promise);
                        if (promise.isDone()) {
                            // 异步的，我们已经完成
                            if (log.isInfoEnabled()) {
                                log.info("已经和【{}】成功建立了连接。", address);
                            }
                            channelFuture.complete(promise.channel());
                        } else if (!promise.isSuccess()) {
                            channelFuture.completeExceptionally(promise.cause());
                        }
                    }
            );
            // 阻塞获取channel
            try {
                channel = channelFuture.get(3, TimeUnit.SECONDS);
            } catch (InterruptedException | ExecutionException | TimeoutException e) {
                log.error("获取通道时，发生异常。", e);
                throw new NettyChannelException(e);
            }
            // 缓存channel
            TrpcBootstrap.CHANNEL_CACHE.put(address, channel);
        }
        if (channel == null) {
            log.error("获取或建立与【{}】的通道时发生了异常。", address);
            throw new NetworkException("获取通道时发生了异常。");
        }
        return channel;
    }
}
