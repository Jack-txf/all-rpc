package com.feng.rpc.core.loadbalancer;

import com.feng.rpc.core.TrpcBootstrap;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Description: 抽象负载均衡
 * @Author: txf
 * @Date: 2025/2/15
 */
public abstract class AbstractLoadBalancer implements LoadBalancer{
    private final Map<String, Selector> cache = new ConcurrentHashMap<>(8); // 负载均衡选择器-缓存
    @Override
    public InetSocketAddress selectServiceAddress(String serviceName, String group) { // 根据组名和服务名选择一个地址
        // 1、优先从cache中获取一个选择器
        Selector selector = cache.get(serviceName);
        // 2、如果没有，就需要为这个service创建一个selector
        if (selector == null) {
            // 从注册中心拿到服务列表
            List<InetSocketAddress> serviceList = TrpcBootstrap.getInstance()
                    .getConfiguration().getRegistryConfig().getRegistry().lookup(serviceName,group);
            // 提供一些算法负责选取合适的节点
            selector = getSelector(serviceList);
            // 将select放入缓存当中
            cache.put(serviceName, selector);
        }
        // 获取可用节点
        return selector.getNext();
    }
    @Override
    public void reLoadBalance(String serviceName, List<InetSocketAddress> addresses) {
        // 我们可以根据新的服务列表生成新的selector
        cache.put(serviceName,getSelector(addresses));
    }

    /**
     * 由子类进行扩展
     * @param serviceList 服务列表
     * @return 负载均衡算法选择器
     */
    protected abstract Selector getSelector(List<InetSocketAddress> serviceList);
}
