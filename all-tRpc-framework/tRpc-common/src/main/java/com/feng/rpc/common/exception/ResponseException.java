package com.feng.rpc.common.exception;

/**
 * @author txf
 * @createTime 2025/2/12
 */
public class ResponseException extends RuntimeException {
    
    private byte code;
    private String msg;
    
    public ResponseException(byte code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }
}
