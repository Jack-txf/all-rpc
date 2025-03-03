package com.feng.rpc.core.spi;


import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.compress.Compressor;
import com.feng.rpc.core.config.ObjectWrapper;
import com.feng.rpc.core.config.RpcConfiguration;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import com.feng.rpc.core.serialize.Serializer;
import com.feng.rpc.core.serialize.SerializerFactory;

import java.util.List;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/3 14:20
 * @注释 spi机制-发现相关配置
 */
public class SpiResolver {
    
    /**
     * 通过spi的方式加载配置项 --------- 只发现负载均衡，压缩，序列化这三个！！！
     * @param configuration 配置上下文
     */
    // 只发现负载均衡，压缩，序列化这三个！！！
    public void loadFromSpi(RpcConfiguration configuration) {
        // 我的spi的文件中配置了很多实现（自由定义，只能配置一个实现，还是多个）
        List<ObjectWrapper<LoadBalancer>> loadBalancerWrappers = SpiHandler.getList(LoadBalancer.class);
        // 将其放入工厂 -- 负载均衡
        if(loadBalancerWrappers != null && !loadBalancerWrappers.isEmpty())
            configuration.setLoadBalancer(loadBalancerWrappers.get(0).getImpl());
        // 压缩
        List<ObjectWrapper<Compressor>> objectWrappers = SpiHandler.getList(Compressor.class);
        if(objectWrappers != null) objectWrappers.forEach(CompressFactory::addCompressor);
        // 序列化
        List<ObjectWrapper<Serializer>> serializerObjectWrappers = SpiHandler.getList(Serializer.class);
        if (serializerObjectWrappers != null)
            serializerObjectWrappers.forEach(SerializerFactory::addSerializer);
    }
}