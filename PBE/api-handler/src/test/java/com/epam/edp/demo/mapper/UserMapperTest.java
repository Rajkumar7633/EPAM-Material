package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto.auth.SignInResponseDTO;
import com.epam.edp.demo.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    void toSignInResponse_validUser_mapsAllFields() {
        UserEntity user = new UserEntity();
        user.setId("user-1");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john@example.com");
        user.setRole("CUSTOMER");

        SignInResponseDTO dto = userMapper.toSignInResponse(user, "token-abc");

        assertNotNull(dto);
        assertEquals("token-abc", dto.getIdToken());
        assertEquals("CUSTOMER", dto.getRole());
        assertEquals("John Doe", dto.getUserName());
        assertEquals("john@example.com", dto.getEmail());
    }

    @Test
    void toSignInResponse_travelAgent_mapsRole() {
        UserEntity user = new UserEntity();
        user.setFirstName("Jane");
        user.setLastName("Agent");
        user.setEmail("agent@example.com");
        user.setRole("TRAVEL_AGENT");

        SignInResponseDTO dto = userMapper.toSignInResponse(user, "token-xyz");

        assertEquals("TRAVEL_AGENT", dto.getRole());
        assertEquals("Jane Agent", dto.getUserName());
    }
}
