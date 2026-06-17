package com.banking.account.repository;

import com.banking.account.entity.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    // 1
    List<Investment> findByInvestmentAccountId(Long accountId);
    // 2 — most held investments (groupBy symbol, limit)
    @Query("SELECT i.symbol, SUM(i.quantity) AS total FROM Investment i GROUP BY i.symbol ORDER BY total DESC")
    List<Object[]> findMostHeldInvestments();
}
