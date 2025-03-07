package com.feng.rpc.springboot.annotation;


import com.feng.rpc.springboot.autoconfig.EnableTrpcAutoConfiguration;
import com.feng.rpc.springboot.autoconfig.EnableTrpcImportRegistrar;
import com.feng.rpc.springboot.autoconfig.TrpcAutoInitializerStart;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @Description: 标识在主启动类上，或者是需要扫描的包中的其中一个类
 * @Author: txf
 * @Date: 2025/3/4
 */

/**
 * 需要注意的是：ImportSelector、ImportBeanDefinitionRegistrar这两个接口都必须依赖于@Import一起使用，而@Import可以单独使用。
 */
@Documented
@Target(value = ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import({EnableTrpcAutoConfiguration.class,
        TrpcAutoInitializerStart.class,
        EnableTrpcImportRegistrar.class})
public @interface EnableTrpc {
    String basePackage() default "";
}
