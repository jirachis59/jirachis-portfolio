package com.jirachis.portfolio.common;

import java.time.Duration;

public interface RateLimiter {
    boolean allow(String key, int limit, Duration duration);
}
