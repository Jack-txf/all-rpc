package com.feng.boot.demo.test;

import com.feng.rpc.common.annotation.TrpcApi;

/**
 * @Description:
 * @Author: txf
 * @Date: 2025/3/6
 */
@TrpcApi
public class UserService implements Haha{
    @Override
    public void haha() {
        System.out.println("asdds");
    }
}
