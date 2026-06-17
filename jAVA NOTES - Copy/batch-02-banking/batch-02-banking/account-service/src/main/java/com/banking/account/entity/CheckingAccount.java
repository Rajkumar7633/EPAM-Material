package com.banking.account.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@DiscriminatorValue("CHECKING")
public class CheckingAccount extends AbstractAccount {

    @Column(name = "monthly_maintenance_fee", precision = 19, scale = 2)
    private BigDecimal monthlyMaintenanceFee = new BigDecimal("15.00");

    @Column(name = "overdraft_limit", precision = 19, scale = 2)
    private BigDecimal overdraftLimit = new BigDecimal("500.00");

    @Column(name = "last_fee_charge_date")
    private LocalDate lastFeeChargeDate;

    @Column(name = "transaction_limit")
    private Integer transactionLimit = 50;

    @Column(name = "transactions_today")
    private Integer transactionsToday = 0;

    // Checking accounts earn no interest
    @Override
    public BigDecimal calculateInterest() {
        return BigDecimal.ZERO;
    }

    // Negative balance allowed up to overdraft limit
    @Override
    public BigDecimal getMinimumBalance() {
        return overdraftLimit.negate();
    }

    @Override
    public boolean isEligibleForWithdrawal(BigDecimal amount) {
        if (transactionsToday >= transactionLimit) return false;
        return getBalance().add(overdraftLimit).compareTo(amount) >= 0;
    }
}
