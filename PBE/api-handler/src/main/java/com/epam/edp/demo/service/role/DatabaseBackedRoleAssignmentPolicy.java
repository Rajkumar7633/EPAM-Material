package com.epam.edp.demo.service.role;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import org.springframework.stereotype.Component;

/**
 * Assigns {@link Role#TRAVEL_AGENT} when the email exists in the Travel Agent privileged list;
 * otherwise {@link Role#CUSTOMER}. Admin auto-assignment from email lists is deferred (Sprint 1 scope).
 */
@Component
public class DatabaseBackedRoleAssignmentPolicy implements RoleAssignmentPolicy {

    private final PrivilegedEmailRepository privilegedEmailRepository;

    public DatabaseBackedRoleAssignmentPolicy(PrivilegedEmailRepository privilegedEmailRepository) {
        this.privilegedEmailRepository = privilegedEmailRepository;
    }

    @Override
    public Role resolveRoleForNewUser(String normalizedEmail) {
        boolean isAdmin = privilegedEmailRepository
                .findByEmailIgnoreCaseAndPrivilegeType(normalizedEmail, PrivilegeType.ADMIN)
                .isPresent();
        if (isAdmin) {
            return Role.ADMIN;
        }

        boolean isTravelAgent = privilegedEmailRepository
                .findByEmailIgnoreCaseAndPrivilegeType(normalizedEmail, PrivilegeType.TRAVEL_AGENT)
                .isPresent();
        if (isTravelAgent) {
            return Role.TRAVEL_AGENT;
        }
        return Role.CUSTOMER;
    }
}
