package com.banking.transaction.service;

import com.banking.transaction.dto.AuditLogDTO;
import com.banking.transaction.entity.AuditLog;
import com.banking.transaction.repository.AuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock AuditRepository auditRepository;
    @InjectMocks AuditService auditService;

    private AuditLog createLog;
    private AuditLog updateLog;

    @BeforeEach
    void setUp() {
        createLog = AuditLog.builder()
                .id(1L).entityType("Account").entityId(1L)
                .action("CREATE").performedBy("admin")
                .details("Account created").createdAt(LocalDateTime.now()).build();

        updateLog = AuditLog.builder()
                .id(2L).entityType("Account").entityId(1L)
                .action("UPDATE").performedBy("system")
                .details("Balance updated").createdAt(LocalDateTime.now()).build();
    }

    @Test
    void log_savesAuditEntry() {
        when(auditRepository.save(any())).thenReturn(createLog);

        AuditLogDTO result = auditService.log("Account", 1L, "CREATE", "admin", "Account created");
        assertThat(result.getAction()).isEqualTo("CREATE");
        assertThat(result.getEntityType()).isEqualTo("Account");
        verify(auditRepository).save(any());
    }

    @Test
    void getByEntity_returnsLogsForEntity() {
        when(auditRepository.findByEntityTypeAndEntityId("Account", 1L))
                .thenReturn(Arrays.asList(createLog, updateLog));

        List<AuditLogDTO> result = auditService.getByEntity("Account", 1L);
        assertThat(result).hasSize(2);
    }

    @Test
    void getByAction_filtersCorrectly() {
        when(auditRepository.findByAction("CREATE")).thenReturn(List.of(createLog));

        List<AuditLogDTO> result = auditService.getByAction("CREATE");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAction()).isEqualTo("CREATE");
    }

    @Test
    void verifyDataIntegrity_withCreateLog_returnsTrue() {
        when(auditRepository.findByEntityTypeAndEntityId("Account", 1L))
                .thenReturn(Arrays.asList(createLog, updateLog));

        boolean result = auditService.verifyDataIntegrity("Account", 1L);
        assertThat(result).isTrue();
    }

    @Test
    void verifyDataIntegrity_noCreateLog_returnsFalse() {
        when(auditRepository.findByEntityTypeAndEntityId("Account", 2L))
                .thenReturn(List.of(updateLog));

        boolean result = auditService.verifyDataIntegrity("Account", 2L);
        assertThat(result).isFalse();
    }
}
