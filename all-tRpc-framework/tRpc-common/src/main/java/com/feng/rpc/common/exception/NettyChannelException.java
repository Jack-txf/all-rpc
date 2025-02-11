package com.feng.rpc.common.exception;

/**
 * @Description: netty获取channel的异常
 * @Author: txf
 * @Date: 2025/2/11
 */
public class NettyChannelException extends RuntimeException {
    public NettyChannelException() {
    }

    public NettyChannelException(String message) {
        super(message);
    }

    public NettyChannelException(Throwable cause) {
        super(cause);
    }
}
