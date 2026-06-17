package com.banking.transaction.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FraudAlertDTO {
    private Long accountId;
    private String alertType;
    private String severity;
    private BigDecimal suspiciousAmount;
    private int transactionCount;
    private LocalDateTime detectedAt;
    private String description;
}
