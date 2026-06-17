package com.epam.edp.demo.service;

public interface RateLimitService {

    void checkRateLimit(String userId, RateLimitAction action);
}
