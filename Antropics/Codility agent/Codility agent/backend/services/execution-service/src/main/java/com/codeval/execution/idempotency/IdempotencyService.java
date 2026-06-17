package com.codeval.execution.idempotency;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.concurrent.TimeUnit;

@Service
public class IdempotencyService {
  private final StringRedisTemplate redisTemplate;
  private final long ttlSeconds;

  public IdempotencyService(
      StringRedisTemplate redisTemplate,
      @Value("${execution.idempotency-ttl-seconds:3600}") long ttlSeconds) {
    this.redisTemplate = redisTemplate;
    this.ttlSeconds = ttlSeconds;
  }

  public String getExistingJobId(String key) {
    return redisTemplate.opsForValue().get(redisKey(key));
  }

  public void storeJobId(String key, String jobId) {
    redisTemplate.opsForValue().set(redisKey(key), jobId, ttlSeconds, TimeUnit.SECONDS);
  }

  private String redisKey(String key) {
    return "idem:execution:" + key;
  }
}
