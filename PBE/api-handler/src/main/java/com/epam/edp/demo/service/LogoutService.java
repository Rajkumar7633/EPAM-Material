package com.epam.edp.demo.service;

import org.springframework.stereotype.Service;

@Service
public class LogoutService {

    private final CurrentUserService currentUserService;
    private final RefreshTokenService refreshTokenService;

    public LogoutService(CurrentUserService currentUserService, RefreshTokenService refreshTokenService) {
        this.currentUserService = currentUserService;
        this.refreshTokenService = refreshTokenService;
    }

    public void logout() {
        var userProfile = currentUserService.currentProfile();
        refreshTokenService.revokeAllForUser(userProfile.userId().toString());
    }
}

