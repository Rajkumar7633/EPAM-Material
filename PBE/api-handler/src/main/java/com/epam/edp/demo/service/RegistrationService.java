package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.registration.RegistrationInitiateResponse;
import com.epam.edp.demo.dto.registration.RegistrationVerifyCodeResponse;

public interface RegistrationService {

    /** Step 1 – validate email uniqueness, persist pending record, send code. */
    RegistrationInitiateResponse initiateRegistration(String firstName, String lastName, String email);

    /** Step 2 – validate code, mark as verified, return one-time verificationToken. */
    RegistrationVerifyCodeResponse verifyCode(String email, String code);

    /** Resend code to same email (resets the code + expiry). */
    void resendCode(String email);

    /** Step 3 – use verificationToken to create the user account with the given password. */
    void completeRegistration(String verificationToken, String password);
}

