package com.feng.rpc.boot.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/5 9:36
 * @注释 trpc结合SpringBoot注册中心配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Registry {
    private String protocol;
    private String host;
}
