package com.feng.server;

import cn.hutool.json.JSONUtil;
import com.feng.model.User;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import com.feng.service.UserServiceImpl;
import java.util.HashMap;
import java.util.Map;

public class SimpleRpcHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        /*
        类名#接口名#参数1#参数2.....
         */
        String paramStr = msg.toString();
        System.out.println("【SimpleRpcHandler 接收到的消息】" + paramStr);
        String[] split = paramStr.split("#");

        String className = split[0];
        String funName = split[1];
        String p1 = split[2];

        Map<String, Object> res = new HashMap<>();
        if ( className.startsWith("UserService") ) {
            if ( funName.startsWith("getUserInfo") ) {
                User user = new UserServiceImpl().getUserInfo(Long.valueOf(p1));
                res.put("user", user);
            }
            else {
                System.out.println("【有错误】");
                res.put("msg", "没有匹配的方法");
            }
        }
        else {
            System.out.println("【有错误】");
            res.put("msg", "这个类");
        }
        // 返回响应结果
        ctx.writeAndFlush(JSONUtil.toJsonStr(res));
    }
}
