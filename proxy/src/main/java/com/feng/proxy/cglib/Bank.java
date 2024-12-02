package com.feng.proxy.cglib;

public class Bank implements Subject{
    private int money;

    @Override
    public void putMoney( int count ) {
        System.out.println("【银行】: 存入 " + count + "元");
        money += count;
    }

    @Override
    public void takMoney( int count ) {
        if ( count > money ) System.out.println("【银行】: 取钱失败,余额不足");
        else {
            System.out.println("【银行】: 取钱 " + count + "元");
            money -= count;
        }
    }
}
