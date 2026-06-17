package com.epam.edp.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demonstrates RBAC enforced server-side (Spring Security). Customers receive 403 on this route.
 */
@RestController
@RequestMapping("/rbac")
@Tag(name = "RBAC", description = "Role checks (US_3)")
public class RbacSmokeController {

    @Operation(summary = "Travel Agent or Admin only")
    @GetMapping("/travel-agent/ping")
    @PreAuthorize("hasAnyRole('TRAVEL_AGENT','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public Map<String, String> travelAgentPing() {
        return Map.of("status", "ok", "scope", "TRAVEL_AGENT_OR_ADMIN");
    }
}
