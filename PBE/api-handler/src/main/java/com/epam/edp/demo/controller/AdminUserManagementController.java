package com.epam.edp.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epam.edp.demo.dto.MessageResponse;
import com.epam.edp.demo.dto.admin.AdminInviteRequestDTO;
import com.epam.edp.demo.dto.admin.AdminStatusUpdateRequestDTO;
import com.epam.edp.demo.dto.admin.AdminUserPageResponseDTO;
import com.epam.edp.demo.service.AdminUserManagementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - User Management", description = "Admin Dashboard users list and actions")
public class AdminUserManagementController {
    private final AdminUserManagementService adminUserManagementService;

    public AdminUserManagementController(AdminUserManagementService adminUserManagementService) {
        this.adminUserManagementService = adminUserManagementService;
    }

    @Operation(summary = "Get paginated admin dashboard users list", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public ResponseEntity<AdminUserPageResponseDTO> getUsers(
            @RequestParam String type,
            @RequestParam(defaultValue = "false") boolean showArchived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                adminUserManagementService.getUsers(type, showArchived, page, size));
    }

    @Operation(summary = "Invite travel agent/admin by email", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/invitations")
    public ResponseEntity<MessageResponse> inviteUser(
            @Valid @RequestBody AdminInviteRequestDTO request) {
        String message = adminUserManagementService.inviteUser(request.email(), request.type());
        return ResponseEntity.ok(new MessageResponse(message));
    }

    @Operation(summary = "Resend invitation email with new temporary password (expired invites only)",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{userId}/invitations/resend")
    public ResponseEntity<MessageResponse> resendInvitation(
            @PathVariable String userId,
            @RequestParam String type) {
        String message = adminUserManagementService.resendInvitation(userId, type);
        return ResponseEntity.ok(new MessageResponse(message));
    }

    @Operation(summary = "Update registered user account status", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/{userId}/status")
    public ResponseEntity<MessageResponse> updateStatus(
            @PathVariable String userId,
            @Valid @RequestBody AdminStatusUpdateRequestDTO request) {
        String message = adminUserManagementService.updateAccountStatus(userId, request.status());
        return ResponseEntity.ok(new MessageResponse(message));
    }
}

