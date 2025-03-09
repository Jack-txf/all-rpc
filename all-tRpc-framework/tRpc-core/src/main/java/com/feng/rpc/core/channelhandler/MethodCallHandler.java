package com.feng.rpc.core.channelhandler;

import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.enumeration.RequestType;
import com.feng.rpc.core.enumeration.RespCode;
import com.feng.rpc.core.protection.RateLimiter;
import com.feng.rpc.core.protection.TokenBuketRateLimiter;
import com.feng.rpc.core.protocol.RequestPayload;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.protocol.TrpcResponse;
import com.feng.rpc.core.service.ServiceConfig;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.SocketAddress;
import java.util.Map;

/**
 * @Description: 方法调用的handler
 * @Author: txf
 * @Date: 2025/2/12
 */
@Slf4j
public class MethodCallHandler extends SimpleChannelInboundHandler<TrpcRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TrpcRequest trpcRequest) throws Exception {
        // 1、先封装部分响应
        TrpcResponse trpcResponse = new TrpcResponse();
        trpcResponse.setRequestId(trpcRequest.getRequestId());
        trpcResponse.setCompressType(trpcRequest.getCompressType());
        trpcResponse.setSerializeType(trpcRequest.getSerializeType());
        // 2、 获得通道
        Channel channel = ctx.channel();

        // 3、 限流
        SocketAddress address = channel.remoteAddress();
        Map<SocketAddress, RateLimiter> rateLimiterIpMap = TrpcBootstrap.getInstance().getConfiguration().getEveryIpRateLimiter();
        RateLimiter limiter = rateLimiterIpMap.get(address);
        if (limiter != null && !limiter.allowRequest()) {
            // 如果限流了，则直接返回限流响应
            trpcResponse.setCode(RespCode.RATE_LIMIT.getCode());
            channel.writeAndFlush(trpcResponse);
            return;
        } else if (limiter == null) {
            limiter = new TokenBuketRateLimiter(10, 10);
            rateLimiterIpMap.put(address, limiter);
        }

        // ①如果是心跳请求
        if (trpcRequest.getRequestType() == RequestType.HEART_BEAT.getId()) {
            // 需要封装响应并且返回
            trpcResponse.setCode(RespCode.SUCCESS_HEART_BEAT.getCode());

        } else { // ②正常请求
            // (1)获取负载
            RequestPayload requestPayload = trpcRequest.getRequestPayload();
            // (2)根据负载的内容进行方法调用
            try {
                Object result = callTargetMethod(requestPayload);
                //if (log.isInfoEnabled()) {
                //    log.info("请求【{}】已经在服务端完成方法调用。 {}", trpcRequest.getRequestId(), result);
                //}
                // （3）封装响应   我们是否需要考虑另外一个问题，响应码，响应类型
                trpcResponse.setCode(RespCode.SUCCESS.getCode());
                trpcResponse.setBody(result);
            } catch (Exception e){
                log.error("编号为【{}】的请求在调用过程中发生异常。",trpcRequest.getRequestId(),e);
                trpcResponse.setCode(RespCode.FAIL.getCode());
            }
        }
        // end、写出响应
        channel.writeAndFlush(trpcResponse);
    }

    private Object callTargetMethod(RequestPayload requestPayload) {
        String methodName = requestPayload.getMethodName();
        Class<?>[] parametersType = requestPayload.getParametersType();
        Object[] parametersValue = requestPayload.getParametersValue();
        String interfaceName = requestPayload.getInterfaceName();

        ServiceConfig<?> serviceConfig = TrpcBootstrap.SERVERS_LIST.get(interfaceName);
        Object refImpl = serviceConfig.getRef(); // 得到具体实现
        // 然后通过反射调用方法
        Object res;
        try {
            Class<?> refClass = refImpl.getClass();
            Method method = refClass.getMethod(methodName, parametersType); // 得到该具体实现方法
            res = method.invoke(refImpl, parametersValue);
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            log.error("调用服务【{}】的方法【{}】时发生了异常。", interfaceName, methodName, e);
            throw new RuntimeException(e);
        }
        return res;
    }
}
