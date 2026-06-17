package com.officesupply.agents;

import com.officesupply.models.AuditLog;
import com.officesupply.repositories.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditAgent {

    private final AuditLogRepository auditLogRepository;

    public AuditAgent(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(String action, String performedBy, String reason) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setPerformedBy(performedBy);
        log.setReason(reason);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
        System.out.printf("📋 AUDIT [%s] %s by %s → %s%n",
                log.getTimestamp(), action, performedBy, reason);
    }
}
