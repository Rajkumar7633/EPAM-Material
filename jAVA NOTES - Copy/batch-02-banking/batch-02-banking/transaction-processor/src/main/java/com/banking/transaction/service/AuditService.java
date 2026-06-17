package com.banking.transaction.service;

import com.banking.transaction.dto.AuditLogDTO;
import com.banking.transaction.entity.AuditLog;
import com.banking.transaction.exception.ResourceNotFoundException;
import com.banking.transaction.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRepository auditRepository;

    // REQUIRES_NEW: audit always persists even if outer transaction rolls back
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLogDTO log(String entityType, Long entityId, String action,
                           String performedBy, String details) {
        AuditLog entry = AuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .performedBy(performedBy)
                .details(details)
                .build();
        return toDTO(auditRepository.save(entry));
    }

    public List<AuditLogDTO> getByEntity(String entityType, Long entityId) {
        return auditRepository.findByEntityTypeAndEntityId(entityType, entityId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getByAction(String action) {
        return auditRepository.findByAction(action).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getAllLogs() {
        return auditRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Verify at least one CREATE log exists for this entity
    public boolean verifyDataIntegrity(String entityType, Long entityId) {
        List<AuditLog> logs = auditRepository.findByEntityTypeAndEntityId(entityType, entityId);
        return logs.stream().anyMatch(l -> "CREATE".equals(l.getAction()));
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    private AuditLogDTO toDTO(AuditLog log) {
        return AuditLogDTO.builder()
                .id(log.getId())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .action(log.getAction())
                .performedBy(log.getPerformedBy())
                .details(log.getDetails())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
