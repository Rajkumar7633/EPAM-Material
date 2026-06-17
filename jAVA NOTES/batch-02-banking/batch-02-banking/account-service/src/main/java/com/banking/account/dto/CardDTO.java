package com.banking.account.dto;

import com.banking.account.entity.CardStatus;
import com.banking.account.entity.CardType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CardDTO {
    private Long id;
    private String cardNumber;      // full on create
    private String maskedCardNumber;// masked on read
    @NotNull private CardType cardType;
    private CardStatus status;
    @Future private LocalDate expiryDate;
    @NotNull private Long accountHolderId;
    private Long linkedAccountId;
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private LocalDateTime createdAt;
}
