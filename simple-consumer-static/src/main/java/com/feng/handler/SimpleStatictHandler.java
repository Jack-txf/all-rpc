package com.feng.handler;

import cn.hutool.json.JSONUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class SimpleStatictHandler extends ChannelInboundHandlerAdapter {
    private CountDownLatch latch = new CountDownLatch(1); // 用于等待结果
    private Map res;
    private Long uid;

    public SimpleStatictHandler(Long uid) {
        this.uid = uid;
    }


    // 从服务器读取返回结果
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        HashMap result = JSONUtil.toBean(msg.toString(), HashMap.class);
        this.res = result;
        latch.countDown();
    }

    public Map<String, Object> getResult() throws InterruptedException {
        latch.await(); // 等待结果
        System.out.println("【rpc处理返回结果】" + res);
        return res; // 返回结果
    }
}
