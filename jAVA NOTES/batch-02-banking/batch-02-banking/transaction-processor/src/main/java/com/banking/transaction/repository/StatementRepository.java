package com.banking.transaction.repository;

import com.banking.transaction.entity.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StatementRepository extends JpaRepository<Statement, Long> {
    List<Statement> findByAccountId(Long accountId);
    Optional<Statement> findByAccountIdAndPeriodStartAndPeriodEnd(Long accountId, LocalDate start, LocalDate end);
}
