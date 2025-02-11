package com.feng.rpc.core.enumeration;

/**
 * 用来标记请求类型
 *
 * @author txf
 * @createTime 2025/2/11
 */
public enum RequestType {
    
    REQUEST((byte)1,"普通请求"),
    HEART_BEAT((byte)2,"心跳检测请求");
    
    private final byte id;
    private final String type;
    
    RequestType(byte id, String type) {
        this.id = id;
        this.type = type;
    }
    
    public byte getId() {
        return id;
    }
    
    public String getType() {
        return type;
    }
}
