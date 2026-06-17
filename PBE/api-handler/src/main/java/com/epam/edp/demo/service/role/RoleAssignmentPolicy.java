package com.epam.edp.demo.service.role;

import com.epam.edp.demo.domain.Role;

/**
 * Strategy for resolving the {@link Role} assigned at user registration (US_3).
 */
public interface RoleAssignmentPolicy {

    Role resolveRoleForNewUser(String normalizedEmail);
}
