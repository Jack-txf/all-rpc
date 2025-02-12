package com.feng.demo.serviceimpl;

import com.feng.demo.api.UserService;
import com.feng.demo.model.User;
import com.feng.rpc.common.annotation.TrpcApi;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@TrpcApi
public class UserServiceImpl implements UserService {
    @Override
    public List<User> getUserByName(String name) {
        log.info("服务提供者 【调用getUserByName】！");
        List<User> users = List.of(new User("txf", 23, "男的", Arrays.asList("唱", "跳", "rap", "篮球")),
                new User("txf", 26, "沃尔玛购物袋", Arrays.asList("抽烟", "喝酒", "烫头")));
        return new ArrayList<>(users);
    }
}
