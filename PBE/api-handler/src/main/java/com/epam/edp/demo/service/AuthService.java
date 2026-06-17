package com.epam.edp.demo.service;

public interface AuthService {
    void validateToken(String bearerToken);
}
