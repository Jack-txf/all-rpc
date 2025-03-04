package com.feng.demo;


import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.discovery.RegistryConfig;

public class ProviderApplication {
    public static void main(String[] args) {
        //TrpcBootstrap.getInstance()
        //        .appName("user-provider")
        //        .nettyPort(8091) // 配置服务端口
        //        // 配置注册中心
        //        .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
        //        .serializeType("jdk")
        //        .compress("gzip")
        //        // 扫描包下的类，然后批量发布接口
        //        .scan("com.feng.demo")
        //        // 启动服务
        //        .start();

        TrpcBootstrap.getInstance()
                .scan("com.feng.demo")
                .start();
    }
}