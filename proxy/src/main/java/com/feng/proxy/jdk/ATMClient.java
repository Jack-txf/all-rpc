package com.feng.proxy.jdk;

import java.lang.reflect.Proxy;
public class ATMClient {
    public static void main(String[] args) {
        System.getProperties().put("sun.misc.ProxyGenerator.saveGeneratedFiles", "true");
        // 创建真实对象
        Bank realBank = new Bank();

        // 创建 InvocationHandler
        ATM atm = new ATM(realBank);

        // 创建代理对象
        Subject proxyBank = (Subject) Proxy.newProxyInstance(
            realBank.getClass().getClassLoader(),      // 类加载器
            realBank.getClass().getInterfaces(),      // 实现的接口
            atm                            // InvocationHandler
        );

        // 使用代理对象执行方法
        proxyBank.takeMoney("userTXF");  // 调用代理的 withdrawMoney 方法
        System.out.println("=====================");
        proxyBank.putMoney(1000);  // 调用代理的 depositMoney 方法

        System.out.println(proxyBank.getClass());
    }
}