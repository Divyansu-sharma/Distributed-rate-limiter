
package com.divyansu.ratelimiter.service.algorithm;

import java.util.Collections;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import com.divyansu.ratelimiter.dto.RateLimitResult;

@Service
public class FixedWindowRateLimiter implements RateLimiterAlgorithm {

    private final StringRedisTemplate redisTemplate;

    private final DefaultRedisScript<Long> fixedWindowScript;

    public FixedWindowRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;

        this.fixedWindowScript = new DefaultRedisScript<>();
        this.fixedWindowScript.setLocation(
                new ClassPathResource("scripts/fixed-window.lua")
        );
        this.fixedWindowScript.setResultType(Long.class);
    }

    @Override
    public RateLimitResult allowRequest(
            String clientId,
            int limit,
            int windowSeconds
    ) {

        long currentTime = System.currentTimeMillis();

        // Calculate fixed window
        long windowMillis = windowSeconds * 1000L;
        long currentWindow = currentTime / windowMillis;

        // Generate Redis key
        String redisKey = "rate_limit:" + clientId + ":" + currentWindow;

        // Calculate expiry until window boundary
        long remainingMillis =
                windowMillis - (currentTime % windowMillis);

        // Execute atomic Lua script
        Long requestCount = redisTemplate.execute(
                fixedWindowScript,
                Collections.singletonList(redisKey),
                String.valueOf(remainingMillis)
        );

        if (requestCount == null) {
            throw new IllegalStateException(
                    "Could not execute rate limiter script"
            );
        }

        // Calculate remaining requests
        long remaining = Math.max(0, limit - requestCount);

        // Calculate reset time
        long resetAfterSeconds =
                (remainingMillis + 999) / 1000;

        long resetTime =
                (currentTime / 1000) + resetAfterSeconds;

        // Calculate retry time
        long retryAfter = requestCount > limit
                ? resetAfterSeconds
                : 0;

        boolean allowed = requestCount <= limit;

        return new RateLimitResult(
                allowed,
                limit,
                remaining,
                resetTime,
                retryAfter
        );
    }
}
