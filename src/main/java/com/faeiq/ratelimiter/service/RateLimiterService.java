package com.faeiq.ratelimiter.service;

import com.faeiq.ratelimiter.config.RateLimiterProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiterService {

    private final RedisTemplate<String, String> redisTemplate;
    private final RateLimiterProperties properties;

    public RateLimiterService(
            RedisTemplate<String, String> redisTemplate,
            RateLimiterProperties properties
    ) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    public boolean isAllowed(String userId) {
        String key = "rate:" + userId;

        String currentCount = redisTemplate.opsForValue().get(key);

        if (currentCount == null) {
            redisTemplate.opsForValue().set(
                    key,
                    "1",
                    Duration.ofSeconds(properties.getWindowSeconds())
            );
            return true;
        }

        int count = Integer.parseInt(currentCount);

        if (count < properties.getMaxRequests()) {
            redisTemplate.opsForValue().increment(key);
            return true;
        }

        return false;
    }
}
