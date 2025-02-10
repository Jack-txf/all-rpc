package com.feng.rpc.core.serialize.impl;

import com.alibaba.fastjson2.JSON;
import com.feng.rpc.core.serialize.Serializer;
import lombok.extern.slf4j.Slf4j;
/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 15:12
 * @注释 json序列化
 */
@Slf4j
public class JsonSerializer implements Serializer {
    @Override
    public byte[] serialize(Object object) {
        if (object == null) {
            return null;
        }
        byte[] result = JSON.toJSONBytes(object);
        if (log.isInfoEnabled()) {
            log.info("对象【{}】已经完成了序列化操作，序列化后的字节数为【{}】", object, result.length);
        }
        return result;

    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        if (bytes == null || clazz == null) {
            return null;
        }
        T t = JSON.parseObject(bytes, clazz);
        if (log.isInfoEnabled()) {
            log.info("类【{}】已经完成了反序列化操作.", clazz);
        }
        return t;
    }

}

