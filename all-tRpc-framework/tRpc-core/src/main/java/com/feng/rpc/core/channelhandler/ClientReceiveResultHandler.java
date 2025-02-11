package com.feng.rpc.core.channelhandler;

import com.feng.rpc.core.protocol.TrpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description: 客户端接收到响应，经过解码之后的处理器
 * @Author: txf
 * @Date: 2025/2/11
 */
@Slf4j
public class ClientReceiveResultHandler extends SimpleChannelInboundHandler<TrpcResponse> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TrpcResponse trpcResponse) throws Exception {

    }
}
