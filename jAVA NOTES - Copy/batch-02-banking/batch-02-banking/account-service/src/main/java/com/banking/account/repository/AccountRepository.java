package com.banking.account.repository;

import com.banking.account.entity.AbstractAccount;
import com.banking.account.entity.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AbstractAccount, Long> {

    // 1
    Optional<AbstractAccount> findByAccountNumber(String accountNumber);
    // 2
    List<AbstractAccount> findByAccountHolderId(Long holderId);
    // 3
    List<AbstractAccount> findByStatus(AccountStatus status);
    // 4 — by discriminator string
    @Query("SELECT a FROM AbstractAccount a WHERE TYPE(a) = :type")
    List<AbstractAccount> findByAccountType(@Param("type") Class<?> type);
    // 5
    List<AbstractAccount> findByBalanceGreaterThan(BigDecimal minBalance);
    // 6 — native
    @Query(value = "SELECT * FROM accounts WHERE account_type = 'SAVINGS' AND balance < :minBalance", nativeQuery = true)
    List<AbstractAccount> findSavingsAccountsWithLowBalance(@Param("minBalance") BigDecimal minBalance);
    // 7 — groupBy for total balance by type
    @Query("SELECT a.accountType, SUM(a.balance) FROM AbstractAccount a GROUP BY a.accountType")
    List<Object[]> getTotalBalanceByType();
    // 8 — groupBy for count by status
    @Query("SELECT a.status, COUNT(a) FROM AbstractAccount a GROUP BY a.status")
    List<Object[]> getAccountCountByStatus();
    // 9 — groupBy for average balance by type
    @Query("SELECT a.accountType, AVG(a.balance) FROM AbstractAccount a GROUP BY a.accountType")
    List<Object[]> getAverageBalanceByType();
}
