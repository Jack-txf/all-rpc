package com.feng.rpc.boot.annotation;

import com.feng.rpc.boot.autoconfig.EnableTrpcAutoConfiguration;
import com.feng.rpc.boot.autoconfig.EnableTrpcImportRegistrar;
import com.feng.rpc.boot.autoconfig.TrpcAutoInitializerStart;
import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

/**
 * @Description: 标识在主启动类上，或者是需要扫描的包中的其中一个类
 * @Author: txf
 * @Date: 2025/3/4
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
