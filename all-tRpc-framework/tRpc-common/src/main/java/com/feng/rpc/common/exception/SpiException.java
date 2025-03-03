package com.feng.rpc.common.exception;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/3 14:30
 * @注释 SPI异常
 */
public class SpiException extends RuntimeException {
    public SpiException(String message) {
        super(message);
    }
}
