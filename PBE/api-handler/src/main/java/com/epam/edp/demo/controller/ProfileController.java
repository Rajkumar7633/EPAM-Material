package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.MessageResponse;
import com.epam.edp.demo.dto.profile.EmailChangeRequest;
import com.epam.edp.demo.dto.profile.EmailVerifyRequest;
import com.epam.edp.demo.dto.profile.ProfileResponse;
import com.epam.edp.demo.dto.profile.SetRequiredPasswordRequest;
import com.epam.edp.demo.dto.profile.UpdatePasswordRequest;
import com.epam.edp.demo.dto.profile.UpdateProfileRequest;
import com.epam.edp.demo.service.RateLimitAction;
import com.epam.edp.demo.service.RateLimitService;
import com.epam.edp.demo.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/users")
@Tag(name = "Profile", description = "User profile management")
public class ProfileController {

    private static final String PASSWORD_UPDATED_MESSAGE = "Password updated successfully";
    private static final String EMAIL_CHANGE_REQUESTED_MESSAGE =
            "Verification email sent. Please check your new email address.";
    private static final String EMAIL_CHANGE_VERIFIED_MESSAGE = "Email address updated successfully";

    private final UserProfileService userProfileService;
    private final RateLimitService rateLimitService;

    public ProfileController(UserProfileService userProfileService, RateLimitService rateLimitService) {
        this.userProfileService = userProfileService;
        this.rateLimitService = rateLimitService;
    }

    @Operation(summary = "Get current user profile", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getProfile(Principal principal) {
        return ResponseEntity.ok(userProfileService.getProfile(principal.getName()));
    }

    @Operation(summary = "Update current user profile", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.PROFILE_UPDATE);
        return ResponseEntity.ok(userProfileService.updateProfile(principal.getName(), request));
    }

    @Operation(summary = "Upload profile photo to S3", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> uploadProfilePhoto(
            Principal principal,
            @RequestParam("photo") MultipartFile photo) throws IOException {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.PHOTO_UPLOAD);
        return ResponseEntity.ok(userProfileService.uploadProfilePhoto(principal.getName(), photo));
    }

    @Operation(summary = "Change current user password", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/me/password")
    public ResponseEntity<MessageResponse> changePassword(
            Principal principal,
            @Valid @RequestBody UpdatePasswordRequest request) {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.PASSWORD_CHANGE);
        userProfileService.changePassword(principal.getName(), request);
        return ResponseEntity.ok(new MessageResponse(PASSWORD_UPDATED_MESSAGE));
    }

    @Operation(summary = "Set a new password after staff invitation login", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/me/password/required")
    public ResponseEntity<MessageResponse> completeRequiredPasswordChange(
            Principal principal,
            @Valid @RequestBody SetRequiredPasswordRequest request) {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.PASSWORD_CHANGE);
        userProfileService.completeRequiredPasswordChange(principal.getName(), request);
        return ResponseEntity.ok(new MessageResponse(PASSWORD_UPDATED_MESSAGE));
    }

    @Operation(summary = "Request email address change", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/me/email-change")
    public ResponseEntity<MessageResponse> requestEmailChange(
            Principal principal,
            @Valid @RequestBody EmailChangeRequest request) {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.EMAIL_CHANGE);
        userProfileService.requestEmailChange(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MessageResponse(EMAIL_CHANGE_REQUESTED_MESSAGE));
    }

    @Operation(summary = "Verify email address change", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/me/email-verify")
    public ResponseEntity<MessageResponse> verifyEmailChange(
            Principal principal,
            @Valid @RequestBody EmailVerifyRequest request) {
        rateLimitService.checkRateLimit(principal.getName(), RateLimitAction.EMAIL_VERIFY);
        userProfileService.verifyEmailChange(principal.getName(), request);
        return ResponseEntity.ok(new MessageResponse(EMAIL_CHANGE_VERIFIED_MESSAGE));
    }
}
