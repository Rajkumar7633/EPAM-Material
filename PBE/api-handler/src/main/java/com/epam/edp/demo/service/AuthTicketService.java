package com.epam.edp.demo.service;

import java.time.Instant;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.domain.RefreshToken;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.RefreshRequest;
import com.epam.edp.demo.dto.RefreshResponse;
import com.epam.edp.demo.dto.SignInRequest;
import com.epam.edp.demo.dto.SignInResponse;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.security.JwtService;

@Service
public class AuthTicketService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthTicketService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public SignInResponse signIn(SignInRequest request) {
        String email = UserAccountService.normalizeEmail(request.email());
        User existing = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (existing != null && existing.isInvitationExpired()) {
            throw new BadCredentialsException(
                    "Invitation credentials have expired. Contact your administrator.");
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Wrong password or email", ex);
        }
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Wrong password or email"));
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.create(user.getId());
        return new SignInResponse(
                accessToken,
                user.getRole().name(),
                user.fullName(),
                user.getEmail(),
                refreshToken.getToken(),
                user.isMustChangePassword());
    }

    public RefreshResponse refresh(RefreshRequest request) {
        RefreshToken old = refreshTokenService.verify(request.refreshToken());
        User user = userRepository.findById(old.getUserId())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        refreshTokenService.revoke(old.getToken());
        RefreshToken newRefreshToken = refreshTokenService.create(user.getId());
        String newAccessToken = jwtService.generateToken(user);
        return new RefreshResponse(newAccessToken, newRefreshToken.getToken());
    }
}
