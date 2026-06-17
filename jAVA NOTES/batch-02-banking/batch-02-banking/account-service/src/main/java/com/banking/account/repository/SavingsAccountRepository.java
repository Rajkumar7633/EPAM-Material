package com.banking.account.repository;

import com.banking.account.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    List<SavingsAccount> findByInterestRateBetween(BigDecimal minRate, BigDecimal maxRate);

    @Query("SELECT s FROM SavingsAccount s WHERE s.status = 'ACTIVE' AND " +
           "(s.lastInterestCalculationDate IS NULL OR s.lastInterestCalculationDate < :date)")
    List<SavingsAccount> findDueForInterest(@Param("date") LocalDate date);
}
