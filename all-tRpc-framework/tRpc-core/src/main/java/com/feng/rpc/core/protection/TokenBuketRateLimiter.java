package com.feng.rpc.core.protection;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/3/7 11:28
 * @注释 令牌桶
 */

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 有一个桶，桶有一个容量，按照一定的速率往桶里面放令牌，请求过来，
 * 先去桶里面拿一个令牌，如果令牌数为0，则拿不到就拒绝，反之，令牌数-1，请求放行。
 */

public class TokenBuketRateLimiter implements RateLimiter {
    private final int capacity; // 桶的容量
    private final int rate; // 速率 -- 每一秒放几个令牌
    private final AtomicInteger tokens; // 令牌数
    private long lastAddTokenTime; // 上次添加令牌的时间

    public TokenBuketRateLimiter(int capacity, int rate) {
        this.capacity = capacity;
        this.rate = rate;
        this.tokens = new AtomicInteger(capacity);
        this.lastAddTokenTime = System.currentTimeMillis();
    }

    @Override
    public boolean allowRequest() {
        long now = System.currentTimeMillis();
        long timeInBetween = now - lastAddTokenTime;
        // 放令牌
        if (timeInBetween >= 1000 / rate) { // 毫秒
            tokens.set(Math.min((int) (tokens.get() + timeInBetween * rate / 1000), capacity));
            lastAddTokenTime = now;
        }

        if (tokens.get() > 0) {
            tokens.decrementAndGet();
            return true;
        }
        return false;
    }
}
