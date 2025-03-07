package com.feng.rpc.core.config;

import com.feng.rpc.common.utils.IdGenerator;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.enumeration.RequestType;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import com.feng.rpc.core.loadbalancer.impl.RoundRobinLoadBalancer;
import com.feng.rpc.core.protection.RateLimiter;
import com.feng.rpc.core.spi.SpiResolver;
import com.feng.rpc.core.xml.Dom4jXmlResolver;
import lombok.*;

import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 全局的配置类，代码配置 --> xml配置 --> 默认项

@Data
@Builder
@AllArgsConstructor
public class RpcConfiguration {
    // 配置信息-->端口号
    private int port = 8094;

    // 配置信息-->应用程序的名字
    private String appName = "default";

    // 分组信息
    private String group = "default";

    // 配置信息-->注册中心
    private RegistryConfig registryConfig = new RegistryConfig("zookeeper://127.0.0.1:2181");

    // 配置信息-->序列化协议 默认支持 [ jdk, json, hessian ]
    private String serializeType = "jdk";

    // 配置信息-->压缩使用的协议
    private String compressType = "gzip";

    // 配置信息-->id发射器
    @Getter
    public IdGenerator idGenerator = new IdGenerator(1, 2);

    // 配置信息-->负载均衡策略
    private LoadBalancer loadBalancer = new RoundRobinLoadBalancer();

    // 为每一个ip配置一个限流器
    private final Map<SocketAddress, RateLimiter> everyIpRateLimiter = new ConcurrentHashMap<>(32);
    // 为每一个ip配置一个断路器，熔断
    //private final Map<SocketAddress, CircuitBreaker> everyIpCircuitBreaker = new ConcurrentHashMap<>(16);

    // 读xml，dom4j
    public RpcConfiguration() {
        // 1、成员变量的默认配置项 ( 还可以点点点配置,参见demo里面的，由TrpcBootstrap提供了)

        // 2、spi机制发现相关配置项 -- 只发现负载均衡，压缩，序列化这三个！！！
        //SpiResolver spiResolver = new SpiResolver();
        //spiResolver.loadFromSpi(this);
        // 3、读取xml获得上边的信息
        //XmlResolver xmlResolver = new XmlResolver();
        //xmlResolver.loadFromXml(this);

        // dom4j解析xml
        Dom4jXmlResolver.loadFromXml(this);
    }

}
