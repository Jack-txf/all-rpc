package com.feng.rpc.springboot.autoconfig;

import com.feng.rpc.core.TrpcBootstrap;
import jakarta.annotation.Resource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;


/**
 * @Description: trpc自动配置并且启动
 * @Author: txf
 * @Date: 2025/3/5
 */
public class TrpcAutoInitializerStart implements ApplicationRunner {
    @Resource
    private TrpcBootstrap trpcBootstrap;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // TODO 如果用了多了 @EnableRpc注解，需要处理一下
        String basePackage = EnableTrpcImportRegistrar.getBasePackage();
        if (basePackage == null) {
            throw new IllegalStateException("未找到 @EnableTrpc 注解的包路径！");
        }
        // 启动框架
        trpcBootstrap.scan(basePackage)
                .start();
        System.out.println("【基本包】" + basePackage);
    }
}
