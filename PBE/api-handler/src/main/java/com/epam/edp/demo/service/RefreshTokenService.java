package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.RefreshToken;

public interface RefreshTokenService {

    RefreshToken create(String userId);

    RefreshToken verify(String token);

    void revoke(String token);

    void revokeAllForUser(String userId);
}
