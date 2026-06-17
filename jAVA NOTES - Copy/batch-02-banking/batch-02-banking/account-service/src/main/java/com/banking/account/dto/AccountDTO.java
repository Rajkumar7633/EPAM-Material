package com.banking.account.dto;

import com.banking.account.entity.AccountStatus;
import com.banking.account.entity.AccountType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountDTO {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private AccountStatus status;
    private AccountType accountType;
    // account holder info
    private Long accountHolderId;
    private String accountHolderName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // savings-specific
    private BigDecimal interestRate;
    private BigDecimal minBalance;
    private Integer monthlyWithdrawalLimit;
    private Integer withdrawalsThisMonth;
    // checking-specific
    private BigDecimal monthlyMaintenanceFee;
    private BigDecimal overdraftLimit;
    private Integer transactionLimit;
    private Integer transactionsToday;
    // investment-specific
    private String riskProfile;
    private BigDecimal portfolioValue;
    private BigDecimal totalInvested;
}
