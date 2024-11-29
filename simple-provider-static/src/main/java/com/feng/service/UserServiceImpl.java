package com.feng.service;

import com.feng.model.User;
import java.util.Arrays;

public class UserServiceImpl implements UserService{
    @Override
    public User getUserInfo(Long uid) {
        System.out.println("【服务提供者，收到用户ID】" + uid);
        return new User("123456789", 23, "张三", Arrays.asList("唱", "跳", "rap", "篮球"));
    }
}
