package com.feng.demo;


import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.discovery.RegistryConfig;

public class ProviderApplication {
    public static void main(String[] args) {
        TrpcBootstrap.getInstance()
                .appName("user-provider")
                // 配置注册中心
                .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
                // 启动服务
                .start();
    }
}