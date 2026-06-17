package com.banking.account.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionDTO {
    private String transactionId;
    private Long   accountId;
    private String type;
    private BigDecimal amount;
    private String status;
    private LocalDateTime timestamp;
    private String description;
}
