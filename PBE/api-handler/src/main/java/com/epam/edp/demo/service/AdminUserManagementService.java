package com.epam.edp.demo.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.domain.AccountStatus;
import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.admin.AdminUserListItemDTO;
import com.epam.edp.demo.dto.admin.AdminUserPageResponseDTO;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import com.epam.edp.demo.repository.UserRepository;

@Service
public class AdminUserManagementService {
    private static final Logger log = LoggerFactory.getLogger(AdminUserManagementService.class);
    private static final DateTimeFormatter DISPLAY =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
                    .withZone(ZoneOffset.UTC);

    private final UserRepository userRepository;
    private final PrivilegedEmailRepository privilegedEmailRepository;
    private final StaffInvitationService staffInvitationService;

    public AdminUserManagementService(
            UserRepository userRepository,
            PrivilegedEmailRepository privilegedEmailRepository,
            StaffInvitationService staffInvitationService) {
        this.userRepository = userRepository;
        this.privilegedEmailRepository = privilegedEmailRepository;
        this.staffInvitationService = staffInvitationService;
    }

    public AdminUserPageResponseDTO getUsers(
            String type,
            boolean showArchived,
            int page,
            int size) {

        Role role = parseRole(type);
        PrivilegeType privilegeType = parsePrivilegeType(type);

        List<User> users = userRepository.findByRole(role);
        List<AdminUserListItemDTO> rows = new ArrayList<>();
        Set<String> existingEmails = users.stream()
                .map(User::getEmail)
                .filter(e -> e != null && !e.isBlank())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        for (User user : users) {
            AccountStatus status = user.getAccountStatus();
            if (!showArchived && status == AccountStatus.ARCHIVED) {
                continue;
            }

            AdminUserListItemDTO item = new AdminUserListItemDTO();
            item.setId(user.getId());
            item.setRegistered(true);
            item.setName(user.fullName());
            item.setEmail(user.getEmail());
            item.setStatus(displayStatus(user));
            item.setDateAdded(formatDate(user.getCreatedAt()));
            item.setLastLoginDate(formatDate(user.getLastLoginAt()));
            rows.add(item);
        }

        List<PrivilegedEmail> invitedEntries = privilegedEmailRepository.findByPrivilegeType(privilegeType);
        for (PrivilegedEmail invited : invitedEntries) {
            String email = invited.getEmail() == null ? "" : invited.getEmail().toLowerCase();
            if (existingEmails.contains(email)) {
                continue;
            }
            AdminUserListItemDTO item = new AdminUserListItemDTO();
            item.setId(invited.getId());
            item.setRegistered(false);
            item.setName("Invited user");
            item.setEmail(invited.getEmail());
            item.setStatus("INVITED");
            item.setDateAdded(formatDate(invited.getCreatedAt()));
            item.setLastLoginDate("—");
            rows.add(item);
        }

        rows.sort(Comparator.comparing(
                r -> parseDateForSort(r.getDateAdded()),
                Comparator.nullsLast(Comparator.reverseOrder())));

        int totalItems = rows.size();
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / size);
        int safePage = Math.max(0, Math.min(page, totalPages - 1));
        int fromIndex = Math.min(safePage * size, totalItems);
        int toIndex = Math.min(fromIndex + size, totalItems);
        List<AdminUserListItemDTO> pageItems = rows.subList(fromIndex, toIndex);

        return new AdminUserPageResponseDTO(
                safePage,
                size,
                totalPages,
                totalItems,
                pageItems);
    }

    public String inviteUser(String email, String type) {
        PrivilegeType privilegeType = parsePrivilegeType(type);
        String normalizedEmail = UserAccountService.normalizeEmail(email);

        if (privilegedEmailRepository.findByEmailIgnoreCaseAndPrivilegeType(normalizedEmail, privilegeType).isPresent()) {
            throw new IllegalArgumentException("Email is already present in the invited list");
        }

        Role role = parseRole(type);
        String label = privilegeType == PrivilegeType.ADMIN ? "Admin" : "Travel Agent";
        String message = staffInvitationService.provisionAndSendInvitation(normalizedEmail, role, label);
        privilegedEmailRepository.save(new PrivilegedEmail(normalizedEmail, privilegeType));
        return message;
    }

    private String displayStatus(User user) {
        if (user.isMustChangePassword()) {
            return user.isInvitationExpired() ? "EXPIRED" : "INVITED";
        }
        return user.getAccountStatus().name();
    }

    public String resendInvitation(String userId, String type) {
        Role expectedRole = parseRole(type);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (user.getRole() != expectedRole) {
            throw new IllegalArgumentException("User role does not match list type");
        }
        String label = expectedRole == Role.ADMIN ? "Admin" : "Travel Agent";
        return staffInvitationService.resendInvitation(user, label);
    }

    public String updateAccountStatus(String userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        AccountStatus targetStatus = AccountStatus.valueOf(status.toUpperCase(Locale.ENGLISH));

        user.setAccountStatus(targetStatus);
        userRepository.save(user);

        return switch (targetStatus) {
            case ACTIVE -> "Profile activated successfully";
            case BLOCKED -> "Profile blocked successfully";
            case ARCHIVED -> "Profile archived successfully";
        };
    }

    private Role parseRole(String type) {
        return switch ((type == null ? "" : type).toUpperCase(Locale.ENGLISH)) {
            case "TRAVEL_AGENT" -> Role.TRAVEL_AGENT;
            case "ADMIN" -> Role.ADMIN;
            default -> throw new IllegalArgumentException("type must be TRAVEL_AGENT or ADMIN");
        };
    }

    private PrivilegeType parsePrivilegeType(String type) {
        return switch ((type == null ? "" : type).toUpperCase(Locale.ENGLISH)) {
            case "TRAVEL_AGENT" -> PrivilegeType.TRAVEL_AGENT;
            case "ADMIN" -> PrivilegeType.ADMIN;
            default -> throw new IllegalArgumentException("type must be TRAVEL_AGENT or ADMIN");
        };
    }

    private String formatDate(Instant instant) {
        if (instant == null) {
            return "—";
        }
        return DISPLAY.format(instant);
    }

    private Instant parseDateForSort(String date) {
        if (date == null || date.isBlank() || "—".equals(date)) {
            return null;
        }
        try {
            return LocalDate.parse(date, DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant();
        } catch (Exception ex) {
            log.warn("Could not parse date for sort: '{}'", date, ex);
            return null;
        }
    }
}

