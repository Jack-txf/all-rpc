package com.feng;

import com.feng.client.UserServiceProxy;
import com.feng.model.User;
import com.feng.service.UserService;

public class ClientMain {
    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        // 创建一个代理的对象
        UserService service = new UserServiceProxy();
        // 模拟本地调用方法, 查看结果
        User user = service.getUserInfo(123456L);
        System.out.println(user);
        long end = System.currentTimeMillis();

        System.out.println("rpc执行耗时：" + (end - start));
    }

}