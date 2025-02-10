package com.feng.rpc.core.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 14:21
 * @注释 描述
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestPayload implements Serializable {
    // 1、接口的名字 -- com.feng.demo.api.UserService
    private String interfaceName;

    // 2、方法的名字 -- getUserByName
    private String methodName;

    // 3、参数列表，参数分为参数类型和具体的参数
    // 参数类型用来确定重载方法，具体的参数用来执行方法调用
    private Class<?>[] parametersType;  // -- {java.long.String}
    private Object[] parametersValue;   // -- "txf"

    // 4、返回值的封装
    private Class<?> returnType;
}
