package com.feng.rpc.boot.config;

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
    private Serializer serializer;
    // 配置信息-->压缩使用的协议
    private Compressor compressor;

    private String loadBalance;

    // 注册中心的配置信息【静态内部类】
    public static class Registry {
        private String protocol;
        private String host;

        public Registry() {
        }

        public Registry(String protocol, String host) {
            this.protocol = protocol;
            this.host = host;
        }

        public String getProtocol() {
            return protocol;
        }

        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        @Override
        public String toString() {
            return "Registry{" +
                    "protocol='" + protocol + '\'' +
                    ", host='" + host + '\'' +
                    '}';
        }
    }
}
