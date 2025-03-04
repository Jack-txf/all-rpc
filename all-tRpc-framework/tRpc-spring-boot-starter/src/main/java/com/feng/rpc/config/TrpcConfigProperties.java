package com.feng.rpc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * @Description: rpc集成springboot的配置文件
 * @Author: txf
 * @Date: 2025/3/4
 */
@EnableConfigurationProperties(TrpcConfigProperties.class)
@ConfigurationProperties(prefix = "trpc")
public class TrpcConfigProperties {
    private String appName;
    private String group;
    private int port;
    // 配置信息-->序列化协议 默认支持 [ jdk, json, hessian ]
    private String serializeType;
    // 配置信息-->压缩使用的协议
    private String compressType;

}
