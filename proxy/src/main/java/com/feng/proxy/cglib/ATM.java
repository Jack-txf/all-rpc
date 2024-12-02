package com.feng.proxy.cglib;

import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;
import java.nio.channels.FileChannel;

public class ATM implements MethodInterceptor {
    @Override
    public Object intercept(Object realObj, Method method, Object[] args, MethodProxy proxy) throws Throwable {
        // 记录日志：方法调用前
        System.out.println("【proxy 前-- atm校验卡号~~】" + method.getName());
        // 调用真实方法
        Object result = proxy.invokeSuper(realObj, args);
        // 记录日志：方法调用后
        System.out.println("【proxy 后-- atm吐出银行卡~~】" + method.getName());
        return result;
    }
}

