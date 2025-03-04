package com.feng.rpc.annotation;

import com.feng.rpc.autoconfig.EnableTrpcSelector;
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
@Import(EnableTrpcSelector.class)
public @interface EnableTrpc {
}
