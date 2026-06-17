package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.AccountStatus;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserManagementServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PrivilegedEmailRepository privilegedEmailRepository;
    @Mock
    private StaffInvitationService staffInvitationService;

    private AdminUserManagementService service;

    @BeforeEach
    void setUp() {
        service = new AdminUserManagementService(
                userRepository, privilegedEmailRepository, staffInvitationService);
    }

    @Test
    void updateAccountStatus_archivedUser_canBeRestoredToActive() {
        User user = new User("archived@example.com", "hash", "A", "B", Role.ADMIN);
        user.setId("user-1");
        user.setAccountStatus(AccountStatus.ARCHIVED);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

        String message = service.updateAccountStatus("user-1", "ACTIVE");

        assertThat(message).isEqualTo("Profile activated successfully");
        assertThat(user.getAccountStatus()).isEqualTo(AccountStatus.ACTIVE);
        verify(userRepository).save(user);
    }
}
