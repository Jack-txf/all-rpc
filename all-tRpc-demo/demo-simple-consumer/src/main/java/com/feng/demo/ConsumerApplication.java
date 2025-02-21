package com.feng.demo;


import com.feng.demo.api.UserService;
import com.feng.demo.model.User;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.service.ReferenceConfig;

import java.util.List;

public class ConsumerApplication {
    public static void main(String[] args) {
        ReferenceConfig<UserService> reference = new ReferenceConfig<>();
        reference.setReference(UserService.class);

        // 1、连接注册中心
        // 2、拉取服务列表
        // 3、选择一个服务并建立连接
        // 4、发送请求，携带一些信息（接口名，参数列表，方法的名字），获得结果
        TrpcBootstrap.getInstance()
                .appName("user-consumer")
                .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
                .serializeType("jdk")
                .compress("gzip")
                .reference(reference);

        UserService userService = reference.get();
        System.out.println("=======================================");
        for (int i = 0; i < 10; i++) {
            System.out.println("【rpc调用开始=============】");
            // 开始时间
            long start = System.currentTimeMillis();
            List<User> users = userService.getUserByName("田小锋q" + i);
            for (User user : users) {
                System.out.println(user);
            }
            // 结束时间
            long end = System.currentTimeMillis();
            System.out.println("rpc执行耗时：" + (end - start));
            System.out.println("【rpc调用=============结束-----】");
        }

    }
}