package com.feng.rpc.common.exception;

/**
 * @author txf
 * @createTime 2025-02-11
 */
public class CompressException extends RuntimeException{
    
    public CompressException() {
    }
    
    public CompressException(String message) {
        super(message);
    }
    
    public CompressException(Throwable cause) {
        super(cause);
    }
}
