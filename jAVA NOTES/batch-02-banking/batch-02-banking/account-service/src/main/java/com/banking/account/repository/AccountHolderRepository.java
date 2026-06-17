package com.banking.account.repository;

import com.banking.account.entity.AccountHolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountHolderRepository extends JpaRepository<AccountHolder, Long> {

    // 1
    Optional<AccountHolder> findByEmail(String email);
    // 2
    Optional<AccountHolder> findByPhoneNumber(String phoneNumber);
    // 3
    @Query("SELECT ah FROM AccountHolder ah WHERE YEAR(CURRENT_DATE) - YEAR(ah.dateOfBirth) > :age")
    List<AccountHolder> findAccountHoldersByAgeGreaterThan(@Param("age") int age);
    // 4
    @Query("SELECT ah FROM AccountHolder ah WHERE ah.accountType = :accountType")
    List<AccountHolder> getAccountHoldersByAccountType(@Param("accountType") String accountType);
    // 5 — native
    @Query(value = "SELECT ah.* FROM account_holders ah JOIN accounts a ON a.account_holder_id = ah.id " +
                   "GROUP BY ah.id HAVING SUM(a.balance) >= :minBalance", nativeQuery = true)
    List<AccountHolder> getHighValueCustomers(@Param("minBalance") BigDecimal minBalance);

    boolean existsByEmail(String email);
}
