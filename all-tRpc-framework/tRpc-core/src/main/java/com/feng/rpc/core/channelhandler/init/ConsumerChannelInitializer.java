package com.feng.rpc.core.channelhandler.init;

import com.feng.rpc.core.channelhandler.ClientReceiveResultHandler;
import com.feng.rpc.core.channelhandler.TrpcRequestEncoder;
import com.feng.rpc.core.channelhandler.TrpcResponseDecoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

/**
 * @Description: 消费者客户端初始化具体类
 * @Author: txf
 * @Date: 2025/2/11
 */
public class ConsumerChannelInitializer extends ChannelInitializer<SocketChannel> {
    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        socketChannel.pipeline()
                // netty自带的日志处理器
                .addLast(new LoggingHandler(LogLevel.DEBUG))
                // 消息编码器-------- 发送请求出去--需要编码
                .addLast(new TrpcRequestEncoder())
                // 入栈的解码器
                .addLast(new TrpcResponseDecoder())
                // 处理结果
                .addLast(new ClientReceiveResultHandler());

    }
}
