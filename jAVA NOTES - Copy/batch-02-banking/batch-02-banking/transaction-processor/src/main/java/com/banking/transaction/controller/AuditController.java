package com.banking.transaction.controller;

import com.banking.transaction.dto.AuditLogDTO;
import com.banking.transaction.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<List<AuditLogDTO>> getAll() {
        return ResponseEntity.ok(auditService.getAllLogs());
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<AuditLogDTO>> getByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(auditService.getByEntity(entityType, entityId));
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<List<AuditLogDTO>> getByAction(@PathVariable String action) {
        return ResponseEntity.ok(auditService.getByAction(action));
    }

    @GetMapping("/integrity/{entityType}/{entityId}")
    public ResponseEntity<Boolean> checkIntegrity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        return ResponseEntity.ok(auditService.verifyDataIntegrity(entityType, entityId));
    }
}
