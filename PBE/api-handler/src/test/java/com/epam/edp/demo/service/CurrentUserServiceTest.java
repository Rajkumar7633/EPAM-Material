package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.MeResponse;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserRepository userRepository;

    private CurrentUserService service;

    @BeforeEach
    void setUp() {
        service = new CurrentUserService(userRepository);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void currentProfile_nullAuthentication_throwsIllegalState() {
        assertThatThrownBy(() -> service.currentProfile())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unauthenticated");
    }

    @Test
    void currentProfile_nonStringPrincipal_throwsIllegalState() {
        var auth = new UsernamePasswordAuthenticationToken(42, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThatThrownBy(() -> service.currentProfile())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unauthenticated");
    }

    @Test
    void currentProfile_userNotFoundInRepo_throwsIllegalState() {
        String userId = UUID.randomUUID().toString();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.currentProfile())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void currentProfile_validAuth_returnsMeResponse() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        MeResponse result = service.currentProfile();

        assertThat(result.email()).isEqualTo("alice@test.com");
        assertThat(result.userName()).isEqualTo("Alice Smith");
        assertThat(result.role()).isEqualTo("CUSTOMER");
    }

    @Test
    void currentProfile_travelAgentRole_returnsCorrectRole() {
        String userId = UUID.randomUUID().toString();
        User user = new User("agent@test.com", "hash", "Bob", "Jones", Role.TRAVEL_AGENT);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        MeResponse result = service.currentProfile();

        assertThat(result.role()).isEqualTo("TRAVEL_AGENT");
    }
}
