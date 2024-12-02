package com.feng.proxy.cglib;

import net.sf.cglib.core.DebuggingClassWriter;
import net.sf.cglib.proxy.Enhancer;

public class CglibMain {
    //public static void main(String[] args) {
    //    System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY, System.getProperty("user.dir"));
    //    // 创建 CGLIB 的 Enhancer 对象
    //    Enhancer enhancer = new Enhancer();
    //    enhancer.setSuperclass(Bank.class);  // 设置目标类
    //    enhancer.setCallback(new ATM());  // 设置方法拦截器
    //
    //    // 创建代理对象
    //    Bank atm = (Bank) enhancer.create();
    //
    //    Bank bank = new Bank();
    //    System.out.println(bank.getClass());
    //    System.out.println(atm.getClass());
    //}

    //接口代理
    public static void main(String[] args) {
        System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY, System.getProperty("user.dir"));
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Subject.class);
        enhancer.setCallback(new SubjectInterceptor());

        Subject subject = (Subject) enhancer.create();
        System.out.println();subject.putMoney(100);
        subject.takMoney(100);
    }
}
