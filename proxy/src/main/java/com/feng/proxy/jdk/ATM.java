package com.feng.proxy.jdk;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
public class ATM implements InvocationHandler {
    private Object realSubject;
    public ATM(Object realSubject) {
        this.realSubject = realSubject;
    }
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 在调用目标方法前记录日志
        System.out.println("【proxy】运行前： " + method.getName());
        // 调用真实对象的方法
        Object result = method.invoke(realSubject, args);
        // 在调用目标方法后记录日志
        System.out.println("【proxy】运行前： " + method.getName());
        return result;
    }
}