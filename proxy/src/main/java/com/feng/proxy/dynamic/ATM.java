package com.feng.proxy.dynamic;

import java.lang.reflect.Method;

// ATM机
public class ATM {
    private Class<Bank> typeClass;
    private Bank bank;


    public ATM() {
    }

    public ATM(Class<Bank> typeClass) {
        this.typeClass = typeClass;
    }

    private Object invoke(String methodName, Object... args) {
        Class<?>[] paramsType =  new Class[args.length];
        for (int i = 0; i < args.length; i++) {
            paramsType[i] = args[i].getClass();
        }

        // 功能名， 参数列表
        if ( typeClass != null ){
            // 创建一个银行对象
            try {
                if ( this.bank ==  null ) this.bank = typeClass.newInstance(); // 如果是空的，创建一个实例
                Method method = typeClass.getMethod(methodName, paramsType);
                return method.invoke(this.bank, args);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "ERROR";
        } else {
            System.out.println("【ATM机没弄好】~~~~~~");
            return "ERROR";
        }
    }

    public Object atmProcess(String methodName, Object... args) {
        System.out.println("【尊贵的客户您好，atm为您服务】");
        return invoke(methodName, args);
    }
}
