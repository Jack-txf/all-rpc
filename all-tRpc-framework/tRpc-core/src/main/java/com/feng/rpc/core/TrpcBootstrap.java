package com.feng.rpc.core;

import com.feng.rpc.core.config.RpcConfiguration;
import com.feng.rpc.core.discovery.RegistryConfig;
import com.feng.rpc.core.loadbalancer.LoadBalancer;
import com.feng.rpc.core.service.ReferenceConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TrpcBootstrap {
    // 单例，每个应用程序只有一个
    private static final TrpcBootstrap trpcBootstrap = new TrpcBootstrap();

    // 配置
    private RpcConfiguration configuration;

    // 构造器私有化
    private TrpcBootstrap() {
        this.configuration = new RpcConfiguration();
    }

    // 获取实例
    public static TrpcBootstrap getInstance() {
        return trpcBootstrap;
    }

    /**
     *  1. 设置应用名称
     */
    public TrpcBootstrap appName( String appName ) {
        configuration.setAppName(appName);
        return this;
    }
    ///  设置组名
    public TrpcBootstrap group(String group) {
        this.getConfiguration().setGroup(group);
        return this;
    }

    /**
     *  2. 设置注册中心是哪个
     */
    public TrpcBootstrap registry( RegistryConfig registryConfig ) {
        configuration.setRegistryConfig(registryConfig); // 设置服务注册中心
        return this;
    }

    /**
     * 3. 配置负载均衡策略
     */
    public TrpcBootstrap loadBalancer(LoadBalancer loadBalancer) {
        //configuration.setLoadBalancer(loadBalancer);
        return this;
    }

    /**
     * end. 服务启动
     */
    public void start() {
    }

    /// ==================================================  消费方
    public TrpcBootstrap reference(ReferenceConfig<?> reference) {
        // 在这个方法里我们是否可以拿到相关的配置项-注册中心
        // reference传进来把我们的一些信息设置进去----------
        // 1、reference需要一个注册中心, 分组信息
        reference.setRegistry(configuration.getRegistryConfig().getRegistry());
        reference.setGroup(getConfiguration().getGroup());
        return this;
    }

    private RpcConfiguration getConfiguration() {
        return configuration;
    }
}
