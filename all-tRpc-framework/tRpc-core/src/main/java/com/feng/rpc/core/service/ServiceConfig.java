package com.feng.rpc.core.service;

/*
  服务信息
 */
public class ServiceConfig<T> {
    // 接口的类型
    private Class<?> interfaceProvider;
    private Object ref; // 真实对象
    private String group = "default"; // 分组
    
    public Class<?> getInterface() {
     return interfaceProvider;
    }

    public void setInterface(Class<?> interfaceProvider) {
     this.interfaceProvider = interfaceProvider;
    }

    public Object getRef() {
     return ref;
    }

    public void setRef(Object ref) {
     this.ref = ref;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGroup() {
        return group;
    }
}