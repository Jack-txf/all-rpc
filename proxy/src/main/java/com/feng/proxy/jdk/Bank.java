package com.feng.proxy.jdk;

public class Bank implements Subject {
    @Override
    public String takeMoney(String uid) {
        System.out.println("【银行---用户】: " + uid);
        putMoney(6666);
        return "【银行】用户" + uid + "取走" + 600 + "元!";
    }
    @Override
    public void putMoney(Integer num) {
        System.out.println("【银行---存入】: " + num + " 元");
    }
}