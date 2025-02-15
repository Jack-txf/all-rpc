package com.feng.rpc.common.exception;

/**
 * @Description: 负载均衡的异常
 * @Author: txf
 * @Date: 2025/2/15
 */
public class LoadBalancerException extends RuntimeException{
    public LoadBalancerException() {
        super();
    }

    public LoadBalancerException(String message) {
        super(message);
    }

}
