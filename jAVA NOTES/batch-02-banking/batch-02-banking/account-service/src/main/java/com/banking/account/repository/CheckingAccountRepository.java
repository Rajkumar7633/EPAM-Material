package com.banking.account.repository;

import com.banking.account.entity.CheckingAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, Long> {

    @Query("SELECT c FROM CheckingAccount c WHERE c.status = 'ACTIVE' AND " +
           "(c.lastFeeChargeDate IS NULL OR c.lastFeeChargeDate < :date)")
    List<CheckingAccount> findDueForFee(@Param("date") LocalDate date);
}
