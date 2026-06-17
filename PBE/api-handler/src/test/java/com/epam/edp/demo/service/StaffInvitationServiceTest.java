package com.epam.edp.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class StaffInvitationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    private StaffInvitationService service;

    @BeforeEach
    void setUp() {
        service = new StaffInvitationService(userRepository, passwordEncoder, emailService);
        ReflectionTestUtils.setField(service, "expirationHours", 24);
        ReflectionTestUtils.setField(service, "loginUrl", "http://localhost:5173/login");
    }

    @Test
    void provisionAndSendInvitation_createsUserAndSendsEmail() {
        when(userRepository.findByEmailIgnoreCase("agent@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-temp");

        String message = service.provisionAndSendInvitation("agent@example.com", Role.TRAVEL_AGENT, "Travel Agent");

        assertThat(message).contains("invited successfully");
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertThat(saved.getEmail()).isEqualTo("agent@example.com");
        assertThat(saved.isMustChangePassword()).isTrue();
        assertThat(saved.getCredentialExpiresAt()).isNotNull();
        verify(emailService).sendStaffInvitationEmail(
                eq("agent@example.com"),
                eq("Travel Agent"),
                anyString(),
                eq(24),
                eq("http://localhost:5173/login"));
    }

    @Test
    void provisionAndSendInvitation_existingRegisteredEmail_throws() {
        User existing = new User("agent@example.com", "hash", "A", "B", Role.TRAVEL_AGENT);
        when(userRepository.findByEmailIgnoreCase("agent@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.provisionAndSendInvitation(
                "agent@example.com", Role.TRAVEL_AGENT, "Travel Agent"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void resendInvitation_expiredInvite_sendsNewCredentials() {
        User user = new User("agent@example.com", "old-hash", "Invited", "User", Role.TRAVEL_AGENT);
        user.setMustChangePassword(true);
        user.setCredentialExpiresAt(Instant.now().minus(2, ChronoUnit.HOURS));
        when(passwordEncoder.encode(anyString())).thenReturn("new-encoded");

        String message = service.resendInvitation(user, "Travel Agent");

        assertThat(message).contains("resent successfully");
        assertThat(user.getCredentialExpiresAt()).isAfter(Instant.now());
        verify(userRepository).save(user);
        verify(emailService).sendStaffInvitationEmail(
                eq("agent@example.com"),
                eq("Travel Agent"),
                anyString(),
                eq(24),
                eq("http://localhost:5173/login"));
    }

    @Test
    void resendInvitation_notExpired_throws() {
        User user = new User("agent@example.com", "hash", "Invited", "User", Role.TRAVEL_AGENT);
        user.setMustChangePassword(true);
        user.setCredentialExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS));

        assertThatThrownBy(() -> service.resendInvitation(user, "Travel Agent"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not expired");
    }
}
