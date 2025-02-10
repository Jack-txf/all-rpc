package com.feng.rpc.core.discovery;

import com.feng.rpc.common.Constant;
import com.feng.rpc.common.exception.DiscoveryException;
import com.feng.rpc.core.discovery.impl.NacosRegistry;
import com.feng.rpc.core.discovery.impl.ZookeeperRegistry;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RegistryConfig {
    // 定义连接的 url zookeeper://127.0.0.1:2181  redis://192.168.12.125:3306
    private final String connectString;

    // 持有一个 Registry
    private Registry registry;

    public RegistryConfig(String connectString) {
        this.connectString = connectString;
        //this.registry = createRegistry(); // new的时候就创建好了注册中心
    }

    public Registry getRegistry() {
        if ( registry == null ) createRegistryConnection();
        return registry;
    }

    /**
     * 可以使用简单工厂来完成
     * @return 具体的注册中心实例
     */
    public void createRegistryConnection() {
        if ( connectString == null ) throw new DiscoveryException("未配置注册中心！");
        // 1、获取注册中心的类型
        String registryType = getRegistryType(connectString,true).toLowerCase().trim();
        log.info("【创建与注册中心的连接~~~】 注册中心的类型： {}", registryType);
        // 2、通过类型获取具体注册中心
        if( registryType.equals("zookeeper") ){
            String host = getRegistryType(connectString, false);
            this.registry = new ZookeeperRegistry(host, Constant.ZK_TIME_OUT);
        } else if (registryType.equals("nacos")){
            String host = getRegistryType(connectString, false);
            this.registry = new NacosRegistry(host, Constant.ZK_TIME_OUT);
        } else {
            throw new DiscoveryException("未发现合适的注册中心。");
        }
    }


    private String getRegistryType(String connectString,boolean ifType){
        String[] typeAndHost = connectString.split("://");
        if(typeAndHost.length != 2){
            throw new RuntimeException("给定的注册中心连接url不合法");
        }
        if(ifType){
            return typeAndHost[0];
        } else {
            return typeAndHost[1];
        }
    }
}
