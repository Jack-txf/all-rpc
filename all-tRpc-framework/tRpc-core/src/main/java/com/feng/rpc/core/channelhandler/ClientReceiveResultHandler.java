package com.feng.rpc.core.channelhandler;

import com.feng.rpc.common.exception.ResponseException;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.enumeration.RespCode;
import com.feng.rpc.core.protocol.TrpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @Description: 客户端接收到响应，经过解码之后的处理器
 * @Author: txf
 * @Date: 2025/2/11
 */
@Slf4j
public class ClientReceiveResultHandler extends SimpleChannelInboundHandler<TrpcResponse> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TrpcResponse trpcResponse) throws Exception {
        // 从全局的挂起的请求中寻找与之匹配的待处理的completableFuture
        CompletableFuture<Object> completableFuture = TrpcBootstrap.PENDING_REQUEST.get(trpcResponse.getRequestId());
        SocketAddress socketAddress = ctx.channel().remoteAddress();

        // Map<SocketAddress, CircuitBreaker> everyIpCircuitBreaker = TrpcBootstrap.getInstance()
        //         .getConfiguration().getEveryIpCircuitBreaker();
        // CircuitBreaker circuitBreaker = everyIpCircuitBreaker.get(socketAddress);

        byte code = trpcResponse.getCode();
        if (code == RespCode.FAIL.getCode()) {
            // circuitBreaker.recordErrorRequest();
            completableFuture.complete(null);
            log.error("当前id为[{}]的请求，返回错误的结果，响应码[{}].",
                    trpcResponse.getRequestId(), trpcResponse.getCode());
            throw new ResponseException(code, RespCode.FAIL.getDesc());

        } else if (code == RespCode.RATE_LIMIT.getCode()) {
            // circuitBreaker.recordErrorRequest();
            completableFuture.complete(null);
            log.error("当前id为[{}]的请求，被限流，响应码[{}].",
                    trpcResponse.getRequestId(), trpcResponse.getCode());
            throw new ResponseException(code, RespCode.RATE_LIMIT.getDesc());

        } else if (code == RespCode.RESOURCE_NOT_FOUND.getCode()) {
            // circuitBreaker.recordErrorRequest();
            completableFuture.complete(null);
            log.error("当前id为[{}]的请求，未找到目标资源，响应码[{}].",
                    trpcResponse.getRequestId(), trpcResponse.getCode());
            throw new ResponseException(code, RespCode.RESOURCE_NOT_FOUND.getDesc());

        } else if (code == RespCode.SUCCESS.getCode()) { // ================= 响应成功！！！！
            // 服务提供方，给予的结果
            Object returnValue = trpcResponse.getBody();
            completableFuture.complete(returnValue);
            //if (log.isInfoEnabled()) {
            //    log.info("以寻找到编号为【{}】的completableFuture，处理响应结果。", trpcResponse.getRequestId());
            //}
        } else if (code == RespCode.SUCCESS_HEART_BEAT.getCode()) {
            completableFuture.complete(null);
            if (log.isInfoEnabled()) {
                log.info("以寻找到编号为【{}】的completableFuture,处理心跳检测，处理响应结果。", trpcResponse.getRequestId());
            }
        } else if (code == RespCode.BECOLSING.getCode()) {
            completableFuture.complete(null);
            if (log.isInfoEnabled()) {
                log.info("当前id为[{}]的请求，访问被拒绝，目标服务器正处于关闭中，响应码[{}].",
                        trpcResponse.getRequestId(), trpcResponse.getCode());
            }
            // 修正负载均衡器
            // 从健康列表中移除
            // TrpcBootstrap.CHANNEL_CACHE.remove(socketAddress);
            // // reLoadBalance
            // LoadBalancer loadBalancer = TrpcBootstrap.getInstance()
            //         .getConfiguration().getLoadBalancer();
            // // 重新进行负载均衡
            // TrpcRequest trpcRequest = TrpcBootstrap.REQUEST_THREAD_LOCAL.get();
            // loadBalancer.reLoadBalance(trpcRequest.getRequestPayload().getInterfaceName()
            //         ,TrpcBootstrap.CHANNEL_CACHE.keySet().stream().toList());

            throw new ResponseException(code, RespCode.BECOLSING.getDesc());
        }
    }
}
