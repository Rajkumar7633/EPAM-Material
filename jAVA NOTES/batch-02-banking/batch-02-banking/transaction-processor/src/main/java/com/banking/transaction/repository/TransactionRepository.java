package com.banking.transaction.repository;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionStatus;
import com.banking.transaction.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // 1 - all transactions for an account (source or destination)
    @Query("SELECT t FROM Transaction t WHERE t.sourceAccountId = :accountId OR t.destinationAccountId = :accountId")
    List<Transaction> findByAccountId(@Param("accountId") Long accountId);

    // 2 - by account and date range
    @Query("SELECT t FROM Transaction t WHERE t.sourceAccountId = :accountId AND t.timestamp BETWEEN :from AND :to")
    List<Transaction> findByAccountIdAndDateRange(
            @Param("accountId") Long accountId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    // 3 - by type
    List<Transaction> findByType(TransactionType type);

    // 4 - by status
    List<Transaction> findByStatus(TransactionStatus status);

    // 5 - high-value transactions
    List<Transaction> findByAmountGreaterThanEqual(BigDecimal minAmount);

    // 6 - suspicious: >= N transactions from account within time window
    @Query("SELECT t FROM Transaction t WHERE t.sourceAccountId = :accountId AND t.timestamp >= :since")
    List<Transaction> findRecentByAccount(@Param("accountId") Long accountId,
                                          @Param("since") LocalDateTime since);

    // 7 - groupBy type, count
    @Query("SELECT t.type, COUNT(t) FROM Transaction t WHERE t.sourceAccountId = :accountId GROUP BY t.type")
    List<Object[]> countByTypeForAccount(@Param("accountId") Long accountId);

    // 8 - groupBy type, sum amount
    @Query("SELECT t.type, SUM(t.amount) FROM Transaction t WHERE t.sourceAccountId = :accountId GROUP BY t.type")
    List<Object[]> sumAmountByTypeForAccount(@Param("accountId") Long accountId);

    // 9 - monthly trend: group by year-month
    @Query(value = "SELECT YEAR(t.timestamp), MONTH(t.timestamp), COUNT(t.id), SUM(t.amount) " +
                   "FROM transactions t WHERE t.source_account_id = :accountId " +
                   "GROUP BY YEAR(t.timestamp), MONTH(t.timestamp) ORDER BY 1, 2",
           nativeQuery = true)
    List<Object[]> getMonthlyTrend(@Param("accountId") Long accountId);
}
