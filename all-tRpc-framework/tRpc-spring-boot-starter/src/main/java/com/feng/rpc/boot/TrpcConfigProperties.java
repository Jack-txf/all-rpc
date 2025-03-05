package com.feng.rpc.boot;

import com.feng.rpc.boot.config.Compressor;
import com.feng.rpc.boot.config.Registry;
import com.feng.rpc.boot.config.Serializer;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Description: rpc集成springboot的配置文件
 * @Author: txf
 * @Date: 2025/3/4
 */
@ConfigurationProperties(prefix = "trpc")
public class TrpcConfigProperties {
    private String appName = "default";
    private String group = "default";
    private int port = 8090;
    private Registry registry = new Registry("zookeeper", "127.0.0.1:2181");

    // 配置信息-->序列化协议 默认支持 [ jdk, json, hessian ]
    private Serializer serializer;
    // 配置信息-->压缩使用的协议
    private Compressor compressor;

    private String loadBalance;
}
