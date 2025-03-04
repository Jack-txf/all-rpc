package com.feng.rpc.core.discovery;

import com.feng.rpc.core.service.ServiceConfig;

import java.net.InetSocketAddress;
import java.util.List;

/*
 * 注册中心的能力： 注册服务, 拉取服务列表
 */
public interface Registry {
    
    /**
     * 注册服务
     * @param serviceConfig 服务的配置内容
     */
    void register(ServiceConfig<?> serviceConfig);
    
    /**
     * 从注册中心拉取服务列表
     * @param serviceName 服务的名称
     * @return 服务的地址
     */
    List<InetSocketAddress> lookup(String serviceName, String group);

    void close();
}