package com.banking.account.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends AbstractAccount {

    // interestRate >= 0 and <= 100
    @DecimalMin("0.0") @DecimalMax("100.0")
    @Column(name = "interest_rate", precision = 5, scale = 2)
    private BigDecimal interestRate = new BigDecimal("3.5");

    @Column(name = "last_interest_calculation_date")
    private LocalDate lastInterestCalculationDate;

    // minBalance > 0
    @DecimalMin("0.01")
    @Column(name = "min_balance", precision = 19, scale = 2)
    private BigDecimal minBalance = new BigDecimal("100.00");

    // monthlyWithdrawalLimit > 0
    @Min(1)
    @Column(name = "monthly_withdrawal_limit")
    private Integer monthlyWithdrawalLimit = 6;

    @Column(name = "withdrawals_this_month")
    private Integer withdrawalsThisMonth = 0;

    // balance * (interestRate / 100 / 12) monthly
    @Override
    public BigDecimal calculateInterest() {
        return getBalance()
                .multiply(interestRate)
                .divide(BigDecimal.valueOf(1200), 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return minBalance;
    }

    @Override
    public boolean isEligibleForWithdrawal(BigDecimal amount) {
        if (withdrawalsThisMonth >= monthlyWithdrawalLimit) return false;
        return getBalance().subtract(amount).compareTo(minBalance) >= 0;
    }
}
