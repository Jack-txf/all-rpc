package com.feng.rpc.springboot.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


/**
 * @Description: rpc集成springboot的配置文件
 * @Author: txf
 * @Date: 2025/3/4
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
@ConfigurationProperties(prefix = "trpc")
public class TrpcConfigProperties {
    private String appName = "default";
    private String group = "default";
    private int port = 8090;
    private Registry registry = new Registry("zookeeper", "127.0.0.1:2181");

    // 配置信息-->序列化协议 默认支持 [ jdk, json, hessian ]
    private Serializer serializer = new Serializer((byte) 1, "jdk", "com.feng.rpc.core.serializer.JdkSerializer");
    // 配置信息-->压缩使用的协议
    private Compressor compressor = new Compressor((byte) 1, "gzip", "com.feng.rpc.core.compress.GzipCompressor");

    private String loadBalance = "com.feng.rpc.core.loadbalancer.impl.RoundRobinLoadBalancer";

    // 注册中心的配置信息【静态内部类】
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Registry {
        private String protocol;
        private String host;
    }

    // 序列化器的配置信息【静态内部类】
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Serializer {
        private byte code;
        private String name;
        private String className;
    }

    // 序列化器的配置信息【静态内部类】
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Compressor {
        private byte code;
        private String name;
        private String className;
    }


}
