package com.officesupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.dto.LoginRequest;
import com.officesupply.dto.SignupRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = org.epam.kata.KataApplication.class)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Full Agent Integration Tests")
public class AgentIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    // ========== AUTH / USER AGENT TESTS ==========

    @Test
    @Order(1)
    @DisplayName("Signup: POST /api/auth/signup - register new employee")
    void testSignup_Employee() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("raj@gmail.com");
        request.setPassword("123456");
        request.setRole("EMPLOYEE");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.email").value("raj@gmail.com"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }

    @Test
    @Order(2)
    @DisplayName("Signup: POST /api/auth/signup - register admin")
    void testSignup_Admin() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("admin@gmail.com");
        request.setPassword("admin123");
        request.setRole("ADMIN");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @Order(3)
    @DisplayName("Signup: duplicate email returns 409")
    void testSignup_DuplicateEmail() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("raj@gmail.com");
        request.setPassword("123456");
        request.setRole("EMPLOYEE");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @Order(4)
    @DisplayName("Signup: short password returns 400")
    void testSignup_ShortPassword() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setEmail("new@gmail.com");
        request.setPassword("12");
        request.setRole("EMPLOYEE");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(5)
    @DisplayName("Login: POST /api/auth/login - valid credentials returns JWT")
    void testLogin_ValidCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("raj@gmail.com");
        request.setPassword("123456");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.email").value("raj@gmail.com"));
    }

    @Test
    @Order(6)
    @DisplayName("Login: invalid credentials returns 401")
    void testLogin_InvalidCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("raj@gmail.com");
        request.setPassword("wrongpass");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(7)
    @DisplayName("Login: non-existent user returns 401")
    void testLogin_NonExistentUser() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("ghost@gmail.com");
        request.setPassword("123456");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(8)
    @DisplayName("Role: GET /api/auth/role/{email} - returns role for existing user")
    void testGetRole_ExistingUser() throws Exception {
        mockMvc.perform(get("/api/auth/role/raj@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.email").value("raj@gmail.com"));
    }

    @Test
    @Order(9)
    @DisplayName("Role: GET /api/auth/role/{email} - returns 404 for unknown user")
    void testGetRole_UnknownUser() throws Exception {
        mockMvc.perform(get("/api/auth/role/nobody@gmail.com"))
                .andExpect(status().isNotFound());
    }

    // ========== FULL PIPELINE: Signup → Login → Get JWT → Use Token ==========

    @Test
    @Order(10)
    @DisplayName("Full Pipeline: signup → login → verify role")
    void testFullAuthPipeline() throws Exception {
        // 1. Signup
        SignupRequest signup = new SignupRequest();
        signup.setEmail("pipeline@gmail.com");
        signup.setPassword("pipeline123");
        signup.setRole("EMPLOYEE");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isOk());

        // 2. Login
        LoginRequest login = new LoginRequest();
        login.setEmail("pipeline@gmail.com");
        login.setPassword("pipeline123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains("token"));
        assertTrue(responseBody.contains("EMPLOYEE"));

        // 3. Verify role
        mockMvc.perform(get("/api/auth/role/pipeline@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }

    @Test
    @Order(11)
    @DisplayName("Admin Pipeline: signup admin → login → verify ADMIN role")
    void testAdminPipeline() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setEmail("superadmin@gmail.com");
        signup.setPassword("admin123");
        signup.setRole("ADMIN");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        LoginRequest login = new LoginRequest();
        login.setEmail("superadmin@gmail.com");
        login.setPassword("admin123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
