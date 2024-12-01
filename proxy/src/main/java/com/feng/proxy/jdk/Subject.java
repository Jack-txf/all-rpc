package com.feng.proxy.jdk;
public interface Subject {
    String takeMoney(String uid); // 取钱的功能
    void putMoney(Integer num); // 存钱的功能
}