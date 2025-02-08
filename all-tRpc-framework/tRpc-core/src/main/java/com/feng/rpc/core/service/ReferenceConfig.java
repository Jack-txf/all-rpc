package com.feng.rpc.core.service;

import com.feng.rpc.core.discovery.Registry;
import com.feng.rpc.core.proxy.handler.ProxyConsumerInvocationHandler;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

@Slf4j
public class ReferenceConfig<T> {
    // 接口类型
    private Class<T> interfaceRef;
    // 注册中心
    private Registry registry;
    // 分组信息
    private String group;

    /**
     * 代理设计模式，生成一个api接口的代理对象，helloYrpc.sayHi("你好");
     * @return 代理对象
     */
    public T get() {
        // 此处一定是使用动态代理完成了一些工作
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader(); // 类加载器
        Class<T>[] classes = new Class[]{interfaceRef}; // 接口类型
        InvocationHandler handler = new ProxyConsumerInvocationHandler(registry,interfaceRef,group);
        // 使用动态代理生成代理对象
        Object helloProxy = Proxy.newProxyInstance(classLoader, classes, handler);
        return (T)helloProxy;
    }

    public void setReference(Class<T> userServiceClass) {
        this.interfaceRef = userServiceClass;
    }

    public Class<T> getInterface() {
        return interfaceRef;
    }

    public void setInterfaceRef(Class<T> interfaceRef) {
        this.interfaceRef = interfaceRef;
    }

    public Registry getRegistry() {
        return registry;
    }

    public void setRegistry(Registry registry) {
        this.registry = registry;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGroup() {
        return group;
    }
}
