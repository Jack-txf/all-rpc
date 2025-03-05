package com.feng.rpc.boot.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/5 9:42
 * @注释 序列化器
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Serializer {
    private byte code;
    private String name;
    private String className;
}
