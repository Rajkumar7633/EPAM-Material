package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.PasswordResetToken;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.ForgotPasswordResponse;
import com.epam.edp.demo.dto.ResetPasswordResponse;
import com.epam.edp.demo.repository.PasswordResetTokenRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.EmailService;
import com.epam.edp.demo.service.PasswordRecoveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordRecoveryServiceImpl implements PasswordRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryServiceImpl.class);

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.password-reset.expiration-minutes:30}")
    private int expirationMinutes;

    @Value("${app.password-reset.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public PasswordRecoveryServiceImpl(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public ForgotPasswordResponse requestPasswordReset(String email) {
        String normalizedEmail = email.trim().toLowerCase();

        // Security: Always return success even if user doesn't exist (prevent user enumeration)
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        
        if (userOpt.isPresent()) {
            // Delete any existing tokens for this email
            tokenRepository.deleteByEmail(normalizedEmail);

            // Generate secure token (UUID)
            String token = UUID.randomUUID().toString();

            // Create token entity
            LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expirationMinutes);
            PasswordResetToken resetToken = new PasswordResetToken(normalizedEmail, token, expiresAt);
            tokenRepository.save(resetToken);

            // Build reset link
            String resetLink = frontendUrl + "/reset-password?token=" + token;

            // Send email with reset link
            try {
                emailService.sendPasswordResetEmail(normalizedEmail, resetLink, expirationMinutes);
                log.info("Password reset link sent to {}", maskEmail(normalizedEmail));
            } catch (Exception e) {
                log.error("Failed to send password reset email to {}: {}", maskEmail(normalizedEmail), e.getMessage());
                // Log the link so developers can test locally without a real SMTP server
                log.warn("=== LOCAL DEV: Password reset link (copy to browser) ===");
                log.warn(resetLink);
                log.warn("========================================================");
            }
        } else {
            log.info("Password reset requested for non-existent email: {}", maskEmail(normalizedEmail));
            // Still wait a bit to prevent timing attacks
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Always return success message (security best practice)
        return new ForgotPasswordResponse(
                "If an account exists with that email, a password reset link has been sent.",
                maskEmail(normalizedEmail)
        );
    }

    @Override
    @Transactional
    public ResetPasswordResponse resetPassword(String token, String newPassword) {
        // Find token
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);

        if (tokenOpt.isEmpty()) {
            throw new InvalidResetTokenException("Invalid or expired reset token");
        }

        PasswordResetToken resetToken = tokenOpt.get();

        // Check if expired
        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new ExpiredResetTokenException("Reset token has expired. Please request a new one.");
        }

        // Find user
        String email = resetToken.getEmail();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update password
        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPasswordHash(hashedPassword);
        userRepository.save(user);

        // Delete used token
        tokenRepository.delete(resetToken);

        log.info("Password successfully reset for user: {}", maskEmail(email));

        return new ResetPasswordResponse("Password has been successfully reset. You can now log in with your new password.");
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@");
        String localPart = parts[0];
        String domain = parts[1];

        if (localPart.length() <= 2) {
            return localPart.charAt(0) + "***@" + domain;
        } else {
            return localPart.charAt(0) + "***" + localPart.charAt(localPart.length() - 1) + "@" + domain;
        }
    }

    // Exception classes
    public static class InvalidResetTokenException extends RuntimeException {
        public InvalidResetTokenException(String message) {
            super(message);
        }
    }

    public static class ExpiredResetTokenException extends RuntimeException {
        public ExpiredResetTokenException(String message) {
            super(message);
        }
    }
}

