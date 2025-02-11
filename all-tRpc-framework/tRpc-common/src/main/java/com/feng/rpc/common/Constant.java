package com.feng.rpc.common;

public class Constant {
    public static final String ZK_CONNECT_PATH = "127.0.0.1:2181";
    public static final int ZK_TIME_OUT = 10000;

    // 服务提供者在zk上注册的路径
    public static final String BASE_PROVIDERS_PATH = "/trpc-metadata/providers";
    public static final String BASE_CONSUMERS_PATH = "/trpc-metadata/consumers";
}
