package com.feng.rpc.boot.autoconfig;

import com.feng.rpc.boot.config.TrpcConfigProperties;
import com.feng.rpc.core.TrpcBootstrap;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @Description: 扫描注解
 * @Author: txf
 * @Date: 2025/3/4
 */
@Data
@AutoConfiguration
@EnableConfigurationProperties({TrpcConfigProperties.class})
public class EnableTrpcAutoConfiguration {
    @Resource
    private TrpcConfigProperties trpcConfigProperties;

    @Bean
    public TrpcBootstrap trpcBootstrap() {
        TrpcBootstrap trpcBootstrap = TrpcBootstrap.getInstance();
        trpcBootstrap.appName(trpcConfigProperties.getAppName());
        trpcBootstrap.group(trpcConfigProperties.getGroup());
        trpcBootstrap.nettyPort(trpcConfigProperties.getPort());
        // trpcBootstrap.registry(trpcConfigProperties.getRegistry());
        // trpcBootstrap.loadBalancer(trpcConfigProperties.getLoadBalance());
        return trpcBootstrap;
    }
}
