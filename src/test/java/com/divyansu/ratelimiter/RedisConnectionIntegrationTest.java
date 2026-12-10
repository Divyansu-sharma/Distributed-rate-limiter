
package com.divyansu.ratelimiter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class RedisConnectionIntegrationTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void shouldConnectToRedisAndStoreData() {

        String key = "rate-limiter:test";
        String value = "Redis Connected";

        // Store data in Redis
        redisTemplate.opsForValue().set(key, value);

        // Retrieve data from Redis
        String result = redisTemplate.opsForValue().get(key);

        // Verify the result
        assertEquals(value, result);

        // Clean up test data
        redisTemplate.delete(key);
    }
}
