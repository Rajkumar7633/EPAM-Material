package com.banking.account.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PortfolioMetricsDTO {
    private Long accountId;
    private BigDecimal totalValue;
    private BigDecimal totalInvested;
    private BigDecimal profitLoss;
    private Double profitLossPercentage;
    private int numberOfHoldings;
    private String riskProfile;
    private Double diversificationScore;
}
