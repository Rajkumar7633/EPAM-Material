package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.RefreshToken;
import com.epam.edp.demo.repository.RefreshTokenRepository;
import com.epam.edp.demo.security.JwtProperties;
import com.epam.edp.demo.service.RefreshTokenService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public RefreshToken create(String userId) {
        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID().toString());
        rt.setUserId(userId);
        rt.setExpiresAt(Instant.now().plusMillis(jwtProperties.getRefreshExpirationMs()));
        rt.setRevoked(false);
        rt.setCreatedAt(Instant.now());
        return refreshTokenRepository.save(rt);
    }

    @Override
    public RefreshToken verify(String token) {
        RefreshToken rt = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));
        if (rt.isRevoked()) {
            throw new IllegalArgumentException("Refresh token has been revoked");
        }
        if (rt.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(rt);
            throw new IllegalArgumentException("Refresh token has expired");
        }
        return rt;
    }

    @Override
    public void revoke(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Override
    public void revokeAllForUser(String userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}
