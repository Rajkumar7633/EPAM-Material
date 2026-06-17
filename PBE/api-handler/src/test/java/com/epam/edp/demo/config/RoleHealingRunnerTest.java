package com.epam.edp.demo.config;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleHealingRunnerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PrivilegedEmailRepository privilegedEmailRepository;

    @Test
    void run_upgradesPrivilegedCustomerToTravelAgent() throws Exception {
        User user = new User("agent@example.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findByRole(Role.CUSTOMER)).thenReturn(List.of(user));
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                "agent@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.of(new PrivilegedEmail("agent@example.com", PrivilegeType.TRAVEL_AGENT)));

        new RoleHealingRunner(userRepository, privilegedEmailRepository).run(null);

        assertThat(user.getRole()).isEqualTo(Role.TRAVEL_AGENT);
        verify(userRepository).save(user);
    }

    @Test
    void run_doesNotUpgradeNonPrivilegedCustomer() throws Exception {
        User user = new User("customer@example.com", "hash", "Bob", "Jones", Role.CUSTOMER);
        when(userRepository.findByRole(Role.CUSTOMER)).thenReturn(List.of(user));
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                "customer@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.empty());

        new RoleHealingRunner(userRepository, privilegedEmailRepository).run(null);

        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        verify(userRepository, never()).save(any());
    }

    @Test
    void run_noCustomerUsers_doesNothing() throws Exception {
        when(userRepository.findByRole(Role.CUSTOMER)).thenReturn(List.of());

        new RoleHealingRunner(userRepository, privilegedEmailRepository).run(null);

        verify(userRepository, never()).save(any());
        verify(privilegedEmailRepository, never()).findByEmailIgnoreCaseAndPrivilegeType(any(), any());
    }

    @Test
    void run_mixedCustomers_onlyUpgradesPrivileged() throws Exception {
        User privileged = new User("vip@example.com", "h", "V", "I", Role.CUSTOMER);
        User regular = new User("reg@example.com", "h", "R", "E", Role.CUSTOMER);
        when(userRepository.findByRole(Role.CUSTOMER)).thenReturn(List.of(privileged, regular));
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                "vip@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.of(new PrivilegedEmail("vip@example.com", PrivilegeType.TRAVEL_AGENT)));
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                "reg@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.empty());

        new RoleHealingRunner(userRepository, privilegedEmailRepository).run(null);

        assertThat(privileged.getRole()).isEqualTo(Role.TRAVEL_AGENT);
        assertThat(regular.getRole()).isEqualTo(Role.CUSTOMER);
        verify(userRepository, times(1)).save(privileged);
        verify(userRepository, never()).save(regular);
    }
}
