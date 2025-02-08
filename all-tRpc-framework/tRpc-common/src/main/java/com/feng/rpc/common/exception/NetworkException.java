package com.feng.rpc.common.exception;

/**
 * @author txf
 * @createTime 2025-01-29
 */
public class NetworkException extends RuntimeException{
    
    public NetworkException() {
    }
    
    public NetworkException(String message) {
        super(message);
    }
    
    public NetworkException(Throwable cause) {
        super(cause);
    }
}
