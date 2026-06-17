package com.banking.account.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerWorthDTO {
    private Long accountHolderId;
    private String fullName;
    private String email;
    private BigDecimal totalBalance;
    private int accountCount;
    private String segment;
}
