package com.banking.transaction.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionStatsDTO {
    private Long accountId;
    private long totalCount;
    private BigDecimal totalAmount;
    private BigDecimal averageAmount;
    private BigDecimal maxAmount;
    private BigDecimal minAmount;
    private Map<String, Long>       countByType;
    private Map<String, BigDecimal> amountByType;
}
