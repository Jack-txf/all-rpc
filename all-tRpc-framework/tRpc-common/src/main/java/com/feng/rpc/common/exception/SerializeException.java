package com.feng.rpc.common.exception;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 15:10
 * @注释 序列化异常
 */
public class SerializeException extends RuntimeException {
    public SerializeException() {
    }

    public SerializeException(String message) {
        super(message);
    }

    public SerializeException(Throwable cause) {
        super(cause);
    }
}
