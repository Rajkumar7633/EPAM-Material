package com.officesupply;

import com.officesupply.agents.AuditAgent;
import com.officesupply.models.AuditLog;
import com.officesupply.repositories.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("AuditAgent Tests")
public class AuditAgentTest {

    @Mock private AuditLogRepository auditLogRepository;
    private AuditAgent auditAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        auditAgent = new AuditAgent(auditLogRepository);
    }

    @Test
    @DisplayName("Log: saves action with correct fields")
    void testLogAction_SavesCorrectly() {
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        auditAgent.logAction("LOGIN_SUCCESS", "raj@gmail.com", "Role: EMPLOYEE");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());

        AuditLog saved = captor.getValue();
        assertEquals("LOGIN_SUCCESS", saved.getAction());
        assertEquals("raj@gmail.com", saved.getPerformedBy());
        assertEquals("Role: EMPLOYEE", saved.getReason());
        assertNotNull(saved.getTimestamp());
    }

    @Test
    @DisplayName("Log: saves APPROVED action")
    void testLogAction_Approved() {
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        auditAgent.logAction("APPROVED", "AI_AGENT", "Stock available");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    @DisplayName("Log: saves REJECTED action")
    void testLogAction_Rejected() {
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        auditAgent.logAction("REJECTED", "APPROVAL_AGENT", "Insufficient stock");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    @DisplayName("Log: saves NOTIFICATION_SENT action")
    void testLogAction_NotificationSent() {
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        auditAgent.logAction("NOTIFICATION_SENT", "SYSTEM", "raj@gmail.com: Request approved");

        verify(auditLogRepository).save(any(AuditLog.class));
    }
}
