package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.role.RoleAssignmentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RoleAssignmentPolicy roleAssignmentPolicy;

    private UserAccountService service;

    @BeforeEach
    void setUp() {
        service = new UserAccountService(userRepository, passwordEncoder, roleAssignmentPolicy);
    }

    @Test
    void normalizeEmail_trimsAndLowercases() {
        assertThat(UserAccountService.normalizeEmail("  ALICE@Example.COM  "))
                .isEqualTo("alice@example.com");
    }

    @Test
    void normalizeEmail_null_returnsEmpty() {
        assertThat(UserAccountService.normalizeEmail(null)).isEmpty();
    }

    @Test
    void normalizeEmail_alreadyNormalized_unchanged() {
        assertThat(UserAccountService.normalizeEmail("bob@test.com")).isEqualTo("bob@test.com");
    }

    @Test
    void register_emailAlreadyExists_throwsEmailAlreadyRegistered() {
        User existing = new User("alice@example.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.register("Alice", "Smith", "ALICE@Example.com", "pass"))
                .isInstanceOf(UserAccountService.EmailAlreadyRegisteredException.class)
                .hasMessageContaining("alice@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_pendingInvitation_throwsIllegalState() {
        User invited = new User("alice@example.com", "hash", "Invited", "User", Role.ADMIN);
        invited.setMustChangePassword(true);
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(invited));

        assertThatThrownBy(() -> service.register("Alice", "Smith", "alice@example.com", "pass"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("invitation is pending");
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_newUser_savesWithHashedPassword() {
        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.empty());
        when(roleAssignmentPolicy.resolveRoleForNewUser("alice@example.com")).thenReturn(Role.CUSTOMER);
        when(passwordEncoder.encode("secret")).thenReturn("hashed-secret");
        User saved = new User("alice@example.com", "hashed-secret", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = service.register("Alice", "Smith", "ALICE@Example.com", "secret");

        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getRole()).isEqualTo(Role.CUSTOMER);
        verify(passwordEncoder).encode("secret");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_privilegedEmail_assignsTravelAgentRole() {
        when(userRepository.findByEmailIgnoreCase("agent@example.com")).thenReturn(Optional.empty());
        when(roleAssignmentPolicy.resolveRoleForNewUser("agent@example.com")).thenReturn(Role.TRAVEL_AGENT);
        when(passwordEncoder.encode("pass")).thenReturn("hashed");
        User saved = new User("agent@example.com", "hashed", "Bob", "Jones", Role.TRAVEL_AGENT);
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = service.register("Bob", "Jones", "agent@example.com", "pass");

        assertThat(result.getRole()).isEqualTo(Role.TRAVEL_AGENT);
    }

    @Test
    void emailAlreadyRegisteredException_messageContainsEmail() {
        var ex = new UserAccountService.EmailAlreadyRegisteredException("test@test.com");
        assertThat(ex.getMessage()).contains("test@test.com");
    }
}
