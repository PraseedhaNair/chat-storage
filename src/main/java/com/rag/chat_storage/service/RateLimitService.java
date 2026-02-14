package com.rag.chat_storage.service;

import com.rag.chat_storage.config.RateLimitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class RateLimitService {

    private final RedisTemplate<String, String> redisTemplate;
    private final RateLimitConfig rateLimitConfig;

    public RateLimitService(RedisTemplate<String, String> redisTemplate, RateLimitConfig rateLimitConfig) {
        this.redisTemplate = redisTemplate;
        this.rateLimitConfig = rateLimitConfig;
    }

    public boolean checkRateLimit(String userId) {
        String cacheKey = "rate_limit:" + userId;

        // Increment the request count for this user
        Long currentCount = redisTemplate.opsForValue().increment(cacheKey);

        if (currentCount == null) {
            // If this is the first request, initialize the count and set expiry
            redisTemplate.opsForValue().set(cacheKey, "1", Duration.ofSeconds(rateLimitConfig.getWindow()));
            return true;  // First request, allowed
        }
        redisTemplate.expire(cacheKey, Duration.ofSeconds(rateLimitConfig.getWindow()));
        // Check if the count is within the allowed limit
        if (currentCount <= rateLimitConfig.getLimit()) {
            // Extend expiry on each valid request (this prevents the key from being evicted before the window expires)
            return true;
        } else {
            return false;  // Rate limit exceeded
        }
    }
}
