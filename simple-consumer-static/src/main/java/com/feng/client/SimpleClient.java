package com.feng.client;

import cn.hutool.json.JSONUtil;
import com.feng.handler.SimpleStatictHandler;
import com.feng.model.User;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

import java.util.Map;

public class SimpleClient {
    private String host;
    private int port;

    public SimpleClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public User sendGetUserInfoMsg(Long uid) {
        NioEventLoopGroup work = new NioEventLoopGroup(2);
        Bootstrap client = new Bootstrap().group(work);
        try {
            client.channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {
                            socketChannel.pipeline().addLast(new StringEncoder(), new StringDecoder(), new SimpleStatictHandler(uid));
                        }
                    });
            Channel channel = client.connect(host, port).sync().channel();
            channel.writeAndFlush("UserService#getUserInfo#"+uid); // 发送数据

            SimpleStatictHandler handler = (SimpleStatictHandler) channel.pipeline().last();
            Map<String, Object> result = handler.getResult();
            if (result.get("user") != null ) {
                return JSONUtil.toBean(result.get("user").toString(), User.class);
            } else {
                return null;
            }
        } catch ( Exception e ) {
            System.out.println(e.getMessage());
        } finally {
            work.shutdownGracefully();
        }
        return null;
    }
}
