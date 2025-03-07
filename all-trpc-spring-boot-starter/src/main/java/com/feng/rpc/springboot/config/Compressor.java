package com.feng.rpc.springboot.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/5 9:43
 * @注释 压缩器
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Compressor {
    private byte code;
    private String name;
    private String className;
}
