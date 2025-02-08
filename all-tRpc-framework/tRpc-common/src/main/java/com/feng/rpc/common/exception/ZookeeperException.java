package com.feng.rpc.common.exception;

/**
 * @author txf
 * @createTime 2025/02/07 15:08:08
 */
public class ZookeeperException extends RuntimeException{
    
    public ZookeeperException() {
    }

    public ZookeeperException(String message) {
        super(message);
    }
    
    public ZookeeperException(Throwable cause) {
        super(cause);
    }
}
