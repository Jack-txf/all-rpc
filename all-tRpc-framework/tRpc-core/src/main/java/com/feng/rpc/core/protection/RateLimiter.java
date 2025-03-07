package com.feng.rpc.core.protection;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/7 11:27
 * @注释 限流策略
 */
public interface RateLimiter {
    /**
     * 是否允许新的请求进入
     * @return true 可以进入  false  拦截
     */
    boolean allowRequest();
}
