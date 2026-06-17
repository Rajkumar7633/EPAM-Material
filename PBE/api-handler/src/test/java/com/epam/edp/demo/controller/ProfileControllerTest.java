package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.profile.EmailChangeRequest;
import com.epam.edp.demo.dto.profile.EmailVerifyRequest;
import com.epam.edp.demo.dto.profile.ProfileResponse;
import com.epam.edp.demo.dto.profile.UpdatePasswordRequest;
import com.epam.edp.demo.dto.profile.UpdateProfileRequest;
import com.epam.edp.demo.exception.EmailAlreadyInUseException;
import com.epam.edp.demo.exception.EmailVerificationTokenNotFoundException;
import com.epam.edp.demo.exception.GlobalExceptionHandler;
import com.epam.edp.demo.exception.InvalidCurrentPasswordException;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.exception.TooManyRequestsException;
import com.epam.edp.demo.service.RateLimitService;
import com.epam.edp.demo.service.UserProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import com.epam.edp.demo.testsupport.MockMvcTestSupport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private UserProfileService userProfileService;

    @Mock
    private RateLimitService rateLimitService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport
                .standaloneSetup(new ProfileController(userProfileService, rateLimitService))
                .setControllerAdvice(new RestExceptionHandler(), new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    private UsernamePasswordAuthenticationToken principal(String userId) {
        return new UsernamePasswordAuthenticationToken(userId, null);
    }

    @Test
    void getProfile_returns200WithBody() throws Exception {
        String userId = "user-123";
        ProfileResponse response = new ProfileResponse(userId, "Alice", "Smith",
                "alice@test.com", "CUSTOMER", "https://example.com/photo.jpg", false, true, "LOCAL");
        when(userProfileService.getProfile(userId)).thenReturn(response);

        mockMvc.perform(get("/users/me").principal(principal(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.email").value("alice@test.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.photoUrl").value("https://example.com/photo.jpg"));
    }

    @Test
    void getProfile_userNotFound_returns404() throws Exception {
        String userId = "missing-user";
        when(userProfileService.getProfile(userId))
                .thenThrow(new ResourceNotFoundException("User not found: " + userId));

        mockMvc.perform(get("/users/me").principal(principal(userId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: " + userId));
    }

    @Test
    void updateProfile_rateLimitExceeded_returns429() throws Exception {
        String userId = "user-123";
        doThrow(new TooManyRequestsException()).when(rateLimitService).checkRateLimit(eq(userId), any());

        String body = "{\"firstName\":\"Bob\"}";

        mockMvc.perform(patch("/users/me")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Too many requests. Please try again later."));
    }

    @Test
    void changePassword_rateLimitExceeded_returns429() throws Exception {
        String userId = "user-123";
        doThrow(new TooManyRequestsException()).when(rateLimitService).checkRateLimit(eq(userId), any());

        String body = "{\"currentPassword\":\"oldPass123\",\"newPassword\":\"newPass456!\"}";

        mockMvc.perform(patch("/users/me/password")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Too many requests. Please try again later."));
    }

    @Test
    void updateProfile_validRequest_returns200() throws Exception {        String userId = "user-123";
        ProfileResponse response = new ProfileResponse(userId, "Bob", "Jones",
                "alice@test.com", "CUSTOMER", "https://example.com/new.jpg", false, true, "LOCAL");
        when(userProfileService.updateProfile(eq(userId), any(UpdateProfileRequest.class)))
                .thenReturn(response);

        String body = "{\"firstName\":\"Bob\",\"lastName\":\"Jones\",\"photoUrl\":\"https://example.com/new.jpg\"}";

        mockMvc.perform(patch("/users/me")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Bob"))
                .andExpect(jsonPath("$.lastName").value("Jones"));
    }

    @Test
    void updateProfile_invalidFirstName_returns400() throws Exception {
        String userId = "user-123";
        String body = "{\"firstName\":\"123Invalid\"}";

        mockMvc.perform(patch("/users/me")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_userNotFound_returns404() throws Exception {
        String userId = "missing-user";
        when(userProfileService.updateProfile(eq(userId), any(UpdateProfileRequest.class)))
                .thenThrow(new ResourceNotFoundException("User not found: " + userId));

        String body = "{\"firstName\":\"Bob\"}";

        mockMvc.perform(patch("/users/me")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: " + userId));
    }

    @Test
    void changePassword_validRequest_returns200() throws Exception {
        String userId = "user-123";
        doNothing().when(userProfileService).changePassword(eq(userId), any());

        String body = "{\"currentPassword\":\"oldPass123\",\"newPassword\":\"newPass456!\"}";

        mockMvc.perform(patch("/users/me/password")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully"));
    }

    @Test
    void changePassword_wrongCurrentPassword_returns400() throws Exception {
        String userId = "user-123";
        doThrow(new InvalidCurrentPasswordException())
                .when(userProfileService).changePassword(eq(userId), any());

        String body = "{\"currentPassword\":\"wrongPass\",\"newPassword\":\"newPass456!\"}";

        mockMvc.perform(patch("/users/me/password")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));
    }

    @Test
    void changePassword_blankNewPassword_returns400() throws Exception {
        String userId = "user-123";
        String body = "{\"currentPassword\":\"oldPass123\",\"newPassword\":\"\"}";

        mockMvc.perform(patch("/users/me/password")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePassword_missingCurrentPassword_whenServiceRejects_returns400() throws Exception {
        String userId = "user-123";
        doThrow(new InvalidCurrentPasswordException())
                .when(userProfileService).changePassword(eq(userId), any(UpdatePasswordRequest.class));
        String body = "{\"newPassword\":\"newPass456!\"}";

        mockMvc.perform(patch("/users/me/password")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));
    }

    @Test
    void requestEmailChange_validRequest_returns202() throws Exception {
        String userId = "user-123";
        doNothing().when(userProfileService).requestEmailChange(eq(userId), any(EmailChangeRequest.class));

        String body = "{\"newEmail\":\"new@test.com\"}";

        mockMvc.perform(post("/users/me/email-change")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Verification email sent. Please check your new email address."));
    }

    @Test
    void requestEmailChange_emailAlreadyInUse_returns409() throws Exception {
        String userId = "user-123";
        doThrow(new EmailAlreadyInUseException())
                .when(userProfileService).requestEmailChange(eq(userId), any(EmailChangeRequest.class));

        String body = "{\"newEmail\":\"taken@test.com\"}";

        mockMvc.perform(post("/users/me/email-change")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email address is already in use"));
    }

    @Test
    void requestEmailChange_invalidEmailFormat_returns400() throws Exception {
        String userId = "user-123";
        String body = "{\"newEmail\":\"not-an-email\"}";

        mockMvc.perform(post("/users/me/email-change")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyEmailChange_validToken_returns200() throws Exception {
        String userId = "user-123";
        doNothing().when(userProfileService).verifyEmailChange(eq(userId), any(EmailVerifyRequest.class));

        String body = "{\"token\":\"some-uuid-token\"}";

        mockMvc.perform(post("/users/me/email-verify")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Email address updated successfully"));
    }

    @Test
    void verifyEmailChange_tokenNotFound_returns404() throws Exception {
        String userId = "user-123";
        doThrow(new EmailVerificationTokenNotFoundException())
                .when(userProfileService).verifyEmailChange(eq(userId), any(EmailVerifyRequest.class));

        String body = "{\"token\":\"bad-token\"}";

        mockMvc.perform(post("/users/me/email-verify")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Email verification token not found or has expired"));
    }

    @Test
    void verifyEmailChange_blankToken_returns400() throws Exception {
        String userId = "user-123";
        String body = "{\"token\":\"\"}";

        mockMvc.perform(post("/users/me/email-verify")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requestEmailChange_rateLimitExceeded_returns429() throws Exception {
        String userId = "user-123";
        doThrow(new TooManyRequestsException()).when(rateLimitService).checkRateLimit(eq(userId), any());

        String body = "{\"newEmail\":\"new@test.com\"}";

        mockMvc.perform(post("/users/me/email-change")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Too many requests. Please try again later."));
    }

    @Test
    void verifyEmailChange_rateLimitExceeded_returns429() throws Exception {
        String userId = "user-123";
        doThrow(new TooManyRequestsException()).when(rateLimitService).checkRateLimit(eq(userId), any());

        String body = "{\"token\":\"some-token\"}";

        mockMvc.perform(post("/users/me/email-verify")
                        .principal(principal(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Too many requests. Please try again later."));
    }
}
