package com.feng.rpc.boot.autoconfig;

import com.feng.rpc.boot.config.TrpcConfigProperties;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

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
}
