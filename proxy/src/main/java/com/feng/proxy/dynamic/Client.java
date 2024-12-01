package com.feng.proxy.dynamic;

// 使用者
public class Client {
    public static void main(String[] args) {
        ATM atm = new ATM(Bank.class);
        Object takeResult = atm.atmProcess("takeMoney", "uid123456");
        System.out.println(takeResult);

        Object o = atm.atmProcess("putMoney", 600);
        System.out.println(o);
    }
}