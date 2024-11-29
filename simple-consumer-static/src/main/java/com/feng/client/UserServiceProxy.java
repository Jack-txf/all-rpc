package com.feng.client;

import com.feng.model.User;
import com.feng.service.UserService;

public class UserServiceProxy implements UserService{

    @Override
    public User getUserInfo(Long uid) {
        // 这个里面去连接服务提供者拿结果
        SimpleClient client = new SimpleClient("127.0.0.1", 9009);
        return client.sendGetUserInfoMsg(uid);
    }
}
