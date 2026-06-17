package com.banking.transaction.dto;

import com.banking.transaction.entity.TransactionStatus;
import com.banking.transaction.entity.TransactionType;
import lombok.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionDTO {
    private Long id;
    private String transactionRef;
    @NotNull private Long sourceAccountId;
    private Long destinationAccountId;
    @NotNull private TransactionType type;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    private TransactionStatus status;
    private String description;
    private LocalDateTime timestamp;
}
