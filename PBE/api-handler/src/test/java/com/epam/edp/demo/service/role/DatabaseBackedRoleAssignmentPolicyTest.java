package com.epam.edp.demo.service.role;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseBackedRoleAssignmentPolicyTest {

    @Mock
    private PrivilegedEmailRepository privilegedEmailRepository;

    private DatabaseBackedRoleAssignmentPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new DatabaseBackedRoleAssignmentPolicy(privilegedEmailRepository);
    }

    @Test
    void resolvesTravelAgentWhenEmailListed() {
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(eq("agent@test.com"), eq(PrivilegeType.ADMIN)))
                .thenReturn(Optional.empty());
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(eq("agent@test.com"), eq(PrivilegeType.TRAVEL_AGENT)))
                .thenReturn(Optional.of(new PrivilegedEmail("agent@test.com", PrivilegeType.TRAVEL_AGENT)));

        assertThat(policy.resolveRoleForNewUser("agent@test.com")).isEqualTo(Role.TRAVEL_AGENT);
    }

    @Test
    void resolvesCustomerWhenEmailNotListed() {
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(any(), eq(PrivilegeType.ADMIN)))
                .thenReturn(Optional.empty());
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(any(), eq(PrivilegeType.TRAVEL_AGENT)))
                .thenReturn(Optional.empty());

        assertThat(policy.resolveRoleForNewUser("random@test.com")).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void resolvesAdminWhenEmailHasAdminPrivilege() {
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                eq("future.admin@company.com"), eq(PrivilegeType.ADMIN)))
                .thenReturn(Optional.of(new PrivilegedEmail("future.admin@company.com", PrivilegeType.ADMIN)));

        assertThat(policy.resolveRoleForNewUser("future.admin@company.com")).isEqualTo(Role.ADMIN);
    }

    @Test
    void resolvesCustomerForEmptyNormalizedEmail() {
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                eq(""), eq(PrivilegeType.ADMIN)))
                .thenReturn(Optional.empty());
        when(privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(
                eq(""), eq(PrivilegeType.TRAVEL_AGENT)))
                .thenReturn(Optional.empty());

        assertThat(policy.resolveRoleForNewUser("")).isEqualTo(Role.CUSTOMER);
    }
}
