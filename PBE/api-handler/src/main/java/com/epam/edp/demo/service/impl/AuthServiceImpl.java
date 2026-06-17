package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.repository.TokenRepository;
import com.epam.edp.demo.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();

    private final TokenRepository tokenRepository;

    public AuthServiceImpl(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Override
    public void validateToken(String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = bearerToken.substring(BEARER_PREFIX_LENGTH);
        if (tokenRepository.getUserId(token).isEmpty()) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }
}
