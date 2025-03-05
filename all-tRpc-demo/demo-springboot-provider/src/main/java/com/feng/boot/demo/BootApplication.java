package com.feng.boot.demo;

import com.feng.rpc.boot.annotation.EnableTrpc;
import com.feng.rpc.boot.autoconfig.EnableTrpcAutoConfiguration;
import com.feng.rpc.boot.config.TrpcConfigProperties;
import com.feng.rpc.core.TrpcBootstrap;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/5 9:49
 * @注释 集成SpringBoot的服务提供者启动类
 */
@SpringBootApplication
@EnableTrpc
public class BootApplication {
    public static void main(String[] args) {
        try {
            ConfigurableApplicationContext context = SpringApplication.run(BootApplication.class, args);
            TrpcBootstrap bean = context.getBean(TrpcBootstrap.class);
            System.out.println("获取 Bean 成功 " + bean);
        } catch (Exception e) {
            System.out.println("获取 Bean 时出现异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
