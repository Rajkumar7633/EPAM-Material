package com.banking.account.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@DiscriminatorValue("INVESTMENT")
public class InvestmentAccount extends AbstractAccount {

    @OneToMany(mappedBy = "investmentAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Investment> investmentPortfolio = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_profile", length = 20)
    private RiskProfile riskProfile = RiskProfile.MODERATE;

    @Column(name = "portfolio_value", precision = 19, scale = 2)
    private BigDecimal portfolioValue = BigDecimal.ZERO;

    @Column(name = "total_invested", precision = 19, scale = 2)
    private BigDecimal totalInvested = BigDecimal.ZERO;

    // Return = current portfolio value minus total invested
    @Override
    public BigDecimal calculateInterest() {
        BigDecimal currentValue = investmentPortfolio.stream()
                .map(Investment::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return currentValue.subtract(totalInvested);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return BigDecimal.ZERO;
    }

    @Override
    public boolean isEligibleForWithdrawal(BigDecimal amount) {
        return getBalance().compareTo(amount) >= 0;
    }
}
