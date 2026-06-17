package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.EmailVerificationToken;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.profile.EmailChangeRequest;
import com.epam.edp.demo.dto.profile.EmailVerifyRequest;
import com.epam.edp.demo.dto.profile.ProfileResponse;
import com.epam.edp.demo.dto.profile.SetRequiredPasswordRequest;
import com.epam.edp.demo.dto.profile.UpdatePasswordRequest;
import com.epam.edp.demo.dto.profile.UpdateProfileRequest;
import com.epam.edp.demo.exception.EmailAlreadyInUseException;
import com.epam.edp.demo.exception.EmailVerificationTokenNotFoundException;
import com.epam.edp.demo.exception.InvalidCurrentPasswordException;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.repository.EmailVerificationTokenRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.EmailService;
import com.epam.edp.demo.service.S3DocumentService;
import com.epam.edp.demo.service.UserProfileService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private static final long EMAIL_TOKEN_VALIDITY_SECONDS = 86400L;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final S3DocumentService s3DocumentService;

    public UserProfileServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailVerificationTokenRepository tokenRepository,
            EmailService emailService,
            S3DocumentService s3DocumentService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.s3DocumentService = s3DocumentService;
    }

    @Override
    public ProfileResponse getProfile(String userId) {
        User user = findUserById(userId);
        return toProfileResponse(user);
    }

    @Override
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        User user = findUserById(userId);
        applyProfileUpdates(user, request);
        User saved = userRepository.save(user);
        return toProfileResponse(saved);
    }

    @Override
    public ProfileResponse uploadProfilePhoto(String userId, MultipartFile photo) throws IOException {
        User user = findUserById(userId);
        String photoUrl = s3DocumentService.uploadProfilePhoto(photo, userId);
        user.setPhotoUrl(photoUrl);
        User saved = userRepository.save(user);
        return toProfileResponse(saved);
    }

    @Override
    public void changePassword(String userId, UpdatePasswordRequest request) {
        User user = findUserById(userId);
        if (user.hasLocalPassword()) {
            if (request.currentPassword() == null || request.currentPassword().isBlank()) {
                throw new InvalidCurrentPasswordException();
            }
            verifyCurrentPassword(request.currentPassword(), user.getPasswordHash());
        }
        applyNewPassword(user, request.newPassword());
        userRepository.save(user);
    }

    @Override
    public void completeRequiredPasswordChange(String userId, SetRequiredPasswordRequest request) {
        User user = findUserById(userId);
        if (!user.isMustChangePassword()) {
            throw new IllegalStateException("Password change is not required for this account");
        }
        applyNewPassword(user, request.newPassword());
        userRepository.save(user);
    }

    @Override
    public void requestEmailChange(String userId, EmailChangeRequest request) {
        String newEmail = request.newEmail().toLowerCase().trim();
        rejectIfEmailTaken(newEmail);
        tokenRepository.deleteByUserId(userId);
        EmailVerificationToken token = new EmailVerificationToken(userId, newEmail, EMAIL_TOKEN_VALIDITY_SECONDS);
        tokenRepository.save(token);
        emailService.sendEmailVerificationEmail(newEmail, token.getToken());
    }

    @Override
    public void verifyEmailChange(String userId, EmailVerifyRequest request) {
        EmailVerificationToken token = tokenRepository.findByToken(request.token())
                .orElseThrow(EmailVerificationTokenNotFoundException::new);
        validateToken(token, userId);
        User user = findUserById(userId);
        String previousEmail = user.getEmail();
        String newEmail = token.getPendingEmail();
        user.setEmail(newEmail);
        userRepository.save(user);
        tokenRepository.delete(token);
        emailService.sendEmailAddressChangedNotification(previousEmail, newEmail);
    }

    private void applyNewPassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        user.setCredentialExpiresAt(null);
        user.addProvider("LOCAL");
    }

    private void validateToken(EmailVerificationToken token, String userId) {
        if (token.isExpired() || !token.getUserId().equals(userId)) {
            throw new EmailVerificationTokenNotFoundException();
        }
    }

    private void rejectIfEmailTaken(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyInUseException();
        }
    }

    private void verifyCurrentPassword(String rawCurrent, String storedHash) {
        if (!passwordEncoder.matches(rawCurrent, storedHash)) {
            throw new InvalidCurrentPasswordException();
        }
    }

    private void applyProfileUpdates(User user, UpdateProfileRequest request) {
        if (request.firstName() != null) {
            user.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName().trim());
        }
        if (request.photoUrl() != null) {
            user.setPhotoUrl(request.photoUrl());
        }
    }

    private User findUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private ProfileResponse toProfileResponse(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name(),
                user.getPhotoUrl(),
                user.isMustChangePassword(),
                user.hasLocalPassword(),
                user.getAuthProvider()
        );
    }
}
