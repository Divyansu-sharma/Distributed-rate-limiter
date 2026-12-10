
package com.divyansu.ratelimiter.service.algorithm;

import com.divyansu.ratelimiter.dto.RateLimitResult;

public interface RateLimiterAlgorithm {

    RateLimitResult allowRequest(
            String clientId,
            int limit,
            int windowSeconds
    );
}
