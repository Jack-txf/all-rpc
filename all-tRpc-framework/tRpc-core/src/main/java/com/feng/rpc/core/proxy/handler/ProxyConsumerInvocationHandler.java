package com.feng.rpc.core.proxy.handler;

import com.feng.rpc.core.discovery.Registry;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class ProxyConsumerInvocationHandler implements InvocationHandler {
    // 此处需要一个注册中心，和一个接口
    private final Registry registry;
    private final Class<?> interfaceRef;
    private String group;

    public ProxyConsumerInvocationHandler(Registry registry, Class<?> interfaceRef,String group) {
        this.registry = registry;
        this.interfaceRef = interfaceRef;
        this.group = group;
    }

    // 生成的代理类，代理类调用接口方法，就会走这里了
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return null;
    }
}
