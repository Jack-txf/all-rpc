package com.feng.rpc.core.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 14:19
 * @注释 响应结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrpcResponse {
    // 请求的id
    private long requestId;
    // 请求的类型，压缩的类型，序列化的方式
    private byte compressType;
    private byte serializeType;
    private long timeStamp;

    // 1 成功，  2 异常
    private byte code;

    // 具体的消息体
    private Object body;
}
