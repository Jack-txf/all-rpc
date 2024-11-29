package com.feng;

import com.feng.server.SimpleRpcHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

public class ServerMain {
    public static void main(String[] args) {
        NioEventLoopGroup boss = new NioEventLoopGroup(1);
        NioEventLoopGroup word = new NioEventLoopGroup();

        ServerBootstrap server = new ServerBootstrap();
        try {
            ChannelFuture future = server.group(boss, word)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new StringDecoder());
                            pipeline.addLast(new StringEncoder());
                            // 添加自定义处理器
                            pipeline.addLast(new SimpleRpcHandler());
                        }
                    }).bind(9009).sync();

            future.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            System.out.println("【服务提供者出现错误】" + e.getMessage());
        } finally {
            boss.shutdownGracefully();
            word.shutdownGracefully();
        }
    }
}