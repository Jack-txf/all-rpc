package com.feng.proxy.dynamic;

// 银行
public class Bank implements Subject{
    @Override
    public String takeMoney(String uid) {
        return uid + " 取出 200 元";
    }

    @Override
    public void putMoney(Integer num) {
        System.out.println("存钱: " + num + "元");
    }
}
