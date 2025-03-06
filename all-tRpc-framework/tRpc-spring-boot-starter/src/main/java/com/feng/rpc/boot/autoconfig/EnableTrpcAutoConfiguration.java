package com.feng.rpc.boot.autoconfig;

import com.feng.rpc.boot.config.TrpcConfigProperties;
import com.feng.rpc.common.utils.IdGenerator;
import com.feng.rpc.core.TrpcBootstrap;
import com.feng.rpc.core.config.RpcConfiguration;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * @Description: 扫描注解
 * @Author: txf
 * @Date: 2025/3/4
 */
@Slf4j
@Data
@AutoConfiguration
@EnableConfigurationProperties({TrpcConfigProperties.class})
public class EnableTrpcAutoConfiguration {
    @Resource
    private TrpcConfigProperties trpcConfigProperties;

    @Bean
    public TrpcBootstrap trpcBootstrap() throws Exception {
        // 设置配置信息
        TrpcBootstrap trpcBootstrap = TrpcBootstrap.getInstance();
        trpcBootstrap.setConfiguration(convertConfiguration());
        return trpcBootstrap;
    }

    // 把SpringBoot的配置文件绑定的配置对象转换成RpcConfiguration
    private RpcConfiguration convertConfiguration() throws Exception {
        String protocol = trpcConfigProperties.getRegistry().getProtocol();
        String host = trpcConfigProperties.getRegistry().getHost();

        Class<?> aClass = Class.forName(trpcConfigProperties.getLoadBalance());
        Constructor<?> constructor = aClass.getConstructor();
        LoadBalancer balancer = (LoadBalancer) constructor.newInstance();

        RpcConfiguration configuration = RpcConfiguration.builder()
                .port(trpcConfigProperties.getPort())
                .appName(trpcConfigProperties.getAppName())
                .group(trpcConfigProperties.getGroup())
                .registryConfig(new RegistryConfig(protocol + "://" + host))
                .serializeType(trpcConfigProperties.getSerializer().getName())
                .compressType(trpcConfigProperties.getCompressor().getName())
                .loadBalancer(balancer)
                .idGenerator(new IdGenerator(1, 2))
                .build();
        // TODO 往工厂里面加
        log.info("【starter的配置】: {}", configuration);
        return configuration;
    }
}
