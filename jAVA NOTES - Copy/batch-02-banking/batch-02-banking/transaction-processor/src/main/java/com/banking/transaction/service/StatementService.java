package com.banking.transaction.service;

import com.banking.transaction.dto.StatementDTO;
import com.banking.transaction.dto.TransactionDTO;
import com.banking.transaction.entity.Statement;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.exception.ResourceNotFoundException;
import com.banking.transaction.repository.StatementRepository;
import com.banking.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final StatementRepository   statementRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionService    transactionService;

    public List<StatementDTO> getByAccountId(Long accountId) {
        return statementRepository.findByAccountId(accountId).stream()
                .map(s -> toDTO(s, false))
                .collect(Collectors.toList());
    }

    public StatementDTO getById(Long id) {
        Statement s = statementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Statement", id));
        return toDTO(s, true);
    }

    // Generate monthly statement: from first to last day of given year/month
    @Transactional
    public StatementDTO generateMonthly(Long accountId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end   = start.withDayOfMonth(start.lengthOfMonth());

        // Reuse existing if already generated
        return statementRepository
                .findByAccountIdAndPeriodStartAndPeriodEnd(accountId, start, end)
                .map(s -> toDTO(s, true))
                .orElseGet(() -> toDTO(buildAndSave(accountId, start, end), true));
    }

    // Generate annual statement: Jan 1 to Dec 31
    @Transactional
    public StatementDTO generateAnnual(Long accountId, int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end   = LocalDate.of(year, 12, 31);

        return statementRepository
                .findByAccountIdAndPeriodStartAndPeriodEnd(accountId, start, end)
                .map(s -> toDTO(s, true))
                .orElseGet(() -> toDTO(buildAndSave(accountId, start, end), true));
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private Statement buildAndSave(Long accountId, LocalDate start, LocalDate end) {
        List<Transaction> txns = transactionRepository.findByAccountIdAndDateRange(
                accountId,
                start.atStartOfDay(),
                end.atTime(23, 59, 59));

        // credits: DEPOSIT + INTEREST into this account
        BigDecimal credits = txns.stream()
                .filter(t -> isCreditForAccount(t, accountId))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // debits: WITHDRAWAL + FEE + TRANSFER out of this account
        BigDecimal debits = txns.stream()
                .filter(t -> isDebitForAccount(t, accountId))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Statement statement = Statement.builder()
                .accountId(accountId)
                .periodStart(start)
                .periodEnd(end)
                .openingBalance(BigDecimal.ZERO) // actual opening balance not tracked here
                .closingBalance(credits.subtract(debits))
                .totalCredits(credits)
                .totalDebits(debits)
                .transactionCount(txns.size())
                .build();

        return statementRepository.save(statement);
    }

    private StatementDTO toDTO(Statement s, boolean includeTransactions) {
        StatementDTO.StatementDTOBuilder b = StatementDTO.builder()
                .id(s.getId())
                .accountId(s.getAccountId())
                .periodStart(s.getPeriodStart())
                .periodEnd(s.getPeriodEnd())
                .openingBalance(s.getOpeningBalance())
                .closingBalance(s.getClosingBalance())
                .totalCredits(s.getTotalCredits())
                .totalDebits(s.getTotalDebits())
                .transactionCount(s.getTransactionCount())
                .generatedAt(s.getGeneratedAt());

        if (includeTransactions) {
            List<TransactionDTO> txns = transactionRepository
                    .findByAccountIdAndDateRange(
                            s.getAccountId(),
                            s.getPeriodStart().atStartOfDay(),
                            s.getPeriodEnd().atTime(23, 59, 59))
                    .stream()
                    .map(transactionService::toDTO)
                    .collect(Collectors.toList());
            b.transactions(txns);
        }

        return b.build();
    }

    private boolean isCreditForAccount(Transaction t, Long accountId) {
        return accountId.equals(t.getDestinationAccountId())
                || (accountId.equals(t.getSourceAccountId())
                    && (t.getType() == TransactionType.DEPOSIT || t.getType() == TransactionType.INTEREST));
    }

    private boolean isDebitForAccount(Transaction t, Long accountId) {
        return accountId.equals(t.getSourceAccountId())
                && (t.getType() == TransactionType.WITHDRAWAL
                    || t.getType() == TransactionType.FEE
                    || t.getType() == TransactionType.TRANSFER);
    }
}
