package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.*;
import com.epam.edp.demo.service.AuthTicketService;
import com.epam.edp.demo.service.CurrentUserService;
import com.epam.edp.demo.service.LogoutService;
import com.epam.edp.demo.service.PasswordRecoveryService;
import com.epam.edp.demo.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import com.epam.edp.demo.testsupport.MockMvcTestSupport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private UserAccountService userAccountService;
    @Mock private AuthTicketService authTicketService;
    @Mock private CurrentUserService currentUserService;
    @Mock private LogoutService logoutService;
    @Mock private PasswordRecoveryService passwordRecoveryService;
    @Mock private com.epam.edp.demo.service.CaptchaService captchaService;
    @Mock private com.epam.edp.demo.service.RegistrationService registrationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport
                .standaloneSetup(new AuthController(userAccountService, authTicketService,
                        currentUserService, logoutService, passwordRecoveryService, captchaService, registrationService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void signUp_returns201() throws Exception {
        when(userAccountService.register(any(), any(), any(), any())).thenReturn(null);

        String body = """
                {"firstName":"John","lastName":"Doe","email":"john@example.com","password":"Pass1234!","captchaToken":"test-token"}
                """;

        mockMvc.perform(post("/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Account created successfully"));
    }

    @Test
    void signIn_returns200() throws Exception {
        SignInResponse response = new SignInResponse("access-token", "CUSTOMER", "John Doe",
                "john@example.com", "refresh-token", false);
        when(authTicketService.signIn(any())).thenReturn(response);

        String body = """
                {"email":"john@example.com","password":"Pass1234!"}
                """;

        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idToken").value("access-token"));
    }

    @Test
    void me_returns200() throws Exception {
        MeResponse meResponse = new MeResponse(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "john@example.com", "John Doe", "CUSTOMER", false);
        when(currentUserService.currentProfile()).thenReturn(meResponse);

        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void signOut_returns200() throws Exception {
        doNothing().when(logoutService).logout();

        mockMvc.perform(post("/auth/sign-out"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }
}
