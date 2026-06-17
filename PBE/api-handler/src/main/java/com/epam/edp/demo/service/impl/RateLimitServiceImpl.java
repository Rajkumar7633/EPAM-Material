package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.exception.TooManyRequestsException;
import com.epam.edp.demo.service.RateLimitAction;
import com.epam.edp.demo.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitServiceImpl implements RateLimitService {

    private static final int PROFILE_UPDATE_CAPACITY = 10;
    private static final int PASSWORD_CHANGE_CAPACITY = 5;
    private static final int EMAIL_CHANGE_CAPACITY = 3;
    private static final int EMAIL_VERIFY_CAPACITY = 5;
    private static final int PHOTO_UPLOAD_CAPACITY = 5;
    private static final Duration REFILL_PERIOD = Duration.ofMinutes(1);

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public void checkRateLimit(String userId, RateLimitAction action) {
        Bucket bucket = buckets.computeIfAbsent(buildKey(userId, action), k -> createBucket(action));
        if (!bucket.tryConsume(1)) {
            throw new TooManyRequestsException();
        }
    }

    private Bucket createBucket(RateLimitAction action) {
        int capacity = resolveCapacity(action);
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillGreedy(capacity, REFILL_PERIOD)
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private int resolveCapacity(RateLimitAction action) {
        if (action == RateLimitAction.PROFILE_UPDATE) {
            return PROFILE_UPDATE_CAPACITY;
        }
        if (action == RateLimitAction.EMAIL_CHANGE) {
            return EMAIL_CHANGE_CAPACITY;
        }
        if (action == RateLimitAction.EMAIL_VERIFY) {
            return EMAIL_VERIFY_CAPACITY;
        }
        if (action == RateLimitAction.PHOTO_UPLOAD) {
            return PHOTO_UPLOAD_CAPACITY;
        }
        return PASSWORD_CHANGE_CAPACITY;
    }

    private String buildKey(String userId, RateLimitAction action) {
        return userId + ":" + action.name();
    }
}
