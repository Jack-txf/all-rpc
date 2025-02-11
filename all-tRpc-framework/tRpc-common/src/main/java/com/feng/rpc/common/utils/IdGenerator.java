package com.feng.rpc.common.utils;

/**
 * @Description: 请求id的生成器
 * @Author: txf
 * @Date: 2025/2/11
 */
public class IdGenerator {

    private final long dataCenterId;
    private final long machineId;
    public IdGenerator(long dataCenterId, long machineId) {
        this.dataCenterId = dataCenterId;
        this.machineId = machineId;
    }

    public long getId(){
        return dataCenterId + machineId + System.currentTimeMillis();
    }
}
