package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.profile.EmailChangeRequest;
import com.epam.edp.demo.dto.profile.EmailVerifyRequest;
import com.epam.edp.demo.dto.profile.ProfileResponse;
import com.epam.edp.demo.dto.profile.SetRequiredPasswordRequest;
import com.epam.edp.demo.dto.profile.UpdatePasswordRequest;
import com.epam.edp.demo.dto.profile.UpdateProfileRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UserProfileService {

    ProfileResponse getProfile(String userId);

    ProfileResponse updateProfile(String userId, UpdateProfileRequest request);

    ProfileResponse uploadProfilePhoto(String userId, MultipartFile photo) throws IOException;

    void changePassword(String userId, UpdatePasswordRequest request);

    void completeRequiredPasswordChange(String userId, SetRequiredPasswordRequest request);

    void requestEmailChange(String userId, EmailChangeRequest request);

    void verifyEmailChange(String userId, EmailVerifyRequest request);
}
