package com.feng;

import com.feng.client.UserServiceProxy;
import com.feng.model.User;
import com.feng.service.UserService;

public class ClientMain {
    public static void main(String[] args) {

        // 创建一个代理的对象
        UserService service = new UserServiceProxy();
        for ( int i = 1; i <= 10; ++i ) {
            long start = System.currentTimeMillis();
            // 模拟本地调用方法, 查看结果
            User user = service.getUserInfo(123456L + i);
            System.out.println(user);
            System.out.println("rpc执行耗时：" + (System.currentTimeMillis() - start));
        }
    }

}