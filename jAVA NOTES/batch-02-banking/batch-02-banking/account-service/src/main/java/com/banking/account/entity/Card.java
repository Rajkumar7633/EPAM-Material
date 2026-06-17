package com.banking.account.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 16 digits, unique
    @Pattern(regexp = "\\d{16}")
    @Column(name = "card_number", unique = true, nullable = false, length = 16)
    private String cardNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 10)
    private CardType cardType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_holder_id", nullable = false)
    private AccountHolder accountHolder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_account_id")
    private AbstractAccount linkedAccount;

    // Must be a future date
    @Future
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    // 3-4 digits, encrypted in production
    @Pattern(regexp = "\\d{3,4}")
    @Column(name = "cvv", length = 4)
    private String cvv;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    @Builder.Default
    private CardStatus status = CardStatus.ACTIVE;

    @Column(name = "daily_limit", precision = 19, scale = 2)
    private BigDecimal dailyLimit = new BigDecimal("5000.00");

    @Column(name = "monthly_limit", precision = 19, scale = 2)
    private BigDecimal monthlyLimit = new BigDecimal("50000.00");

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Masked display — last 4 digits only
    public String getMaskedCardNumber() {
        return "**** **** **** " + cardNumber.substring(12);
    }
}
