package com.feng.rpc.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 9:32
 * @注释 被框架扫描发布接口的注解
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface TrpcApi {
    // 分组
    String group() default "default";
}
