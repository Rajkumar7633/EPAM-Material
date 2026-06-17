package com.banking.transaction.service;

import com.banking.transaction.dto.FraudAlertDTO;
import com.banking.transaction.dto.TransactionDTO;
import com.banking.transaction.dto.TransactionStatsDTO;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionStatus;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.exception.ResourceNotFoundException;
import com.banking.transaction.exception.TransactionProcessingException;
import com.banking.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private static final BigDecimal HIGH_VALUE_THRESHOLD    = new BigDecimal("50000");
    private static final BigDecimal SUSPICIOUS_AMOUNT       = new BigDecimal("5000");
    private static final int        SUSPICIOUS_COUNT        = 3;
    private static final int        VELOCITY_COUNT          = 10;
    private static final int        FRAUD_WINDOW_MINUTES    = 60;

    private final TransactionRepository transactionRepository;

    // ── CRUD ──────────────────────────────────────────────────────────────

    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public TransactionDTO getById(Long id) {
        return toDTO(findById(id));
    }

    public List<TransactionDTO> getByAccountId(Long accountId) {
        return transactionRepository.findByAccountId(accountId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getByDateRange(Long accountId, LocalDateTime from, LocalDateTime to) {
        return transactionRepository.findByAccountIdAndDateRange(accountId, from, to).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionDTO createTransaction(TransactionDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new TransactionProcessingException("Amount must be positive");

        Transaction txn = Transaction.builder()
                .transactionRef(generateRef())
                .sourceAccountId(dto.getSourceAccountId())
                .destinationAccountId(dto.getDestinationAccountId())
                .type(dto.getType())
                .amount(dto.getAmount())
                .status(TransactionStatus.PENDING)
                .description(dto.getDescription())
                .build();

        Transaction saved = transactionRepository.save(txn);
        saved.setStatus(TransactionStatus.COMPLETED);
        return toDTO(transactionRepository.save(saved));
    }

    // ── Statistics / Stream aggregations ─────────────────────────────────

    // groupingBy type → count and sum
    public TransactionStatsDTO getAccountStats(Long accountId) {
        List<Transaction> txns = transactionRepository.findByAccountId(accountId);

        Map<String, Long> countByType = txns.stream()
                .collect(Collectors.groupingBy(t -> t.getType().name(), Collectors.counting()));

        Map<String, BigDecimal> amountByType = txns.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getType().name(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        BigDecimal total = txns.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg   = txns.isEmpty() ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(txns.size()), 2, RoundingMode.HALF_UP);
        Optional<BigDecimal> max = txns.stream().map(Transaction::getAmount).max(BigDecimal::compareTo);
        Optional<BigDecimal> min = txns.stream().map(Transaction::getAmount).min(BigDecimal::compareTo);

        return TransactionStatsDTO.builder()
                .accountId(accountId)
                .totalCount(txns.size())
                .totalAmount(total)
                .averageAmount(avg)
                .maxAmount(max.orElse(BigDecimal.ZERO))
                .minAmount(min.orElse(BigDecimal.ZERO))
                .countByType(countByType)
                .amountByType(amountByType)
                .build();
    }

    // groupBy year-month → map of "YYYY-MM" → total amount
    public Map<String, BigDecimal> getMonthlyTrend(Long accountId) {
        return transactionRepository.findByAccountId(accountId).stream()
                .filter(t -> t.getTimestamp() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getTimestamp().getYear() + "-" +
                             String.format("%02d", t.getTimestamp().getMonthValue()),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    // category breakdown: credits vs debits
    public Map<String, BigDecimal> getCategoryBreakdown(Long accountId) {
        return transactionRepository.findByAccountId(accountId).stream()
                .collect(Collectors.groupingBy(
                        t -> isCreditType(t.getType()) ? "CREDIT" : "DEBIT",
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    // ── Fraud detection ───────────────────────────────────────────────────

    public List<FraudAlertDTO> detectFraud(Long accountId) {
        List<FraudAlertDTO> alerts = new ArrayList<>();
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(FRAUD_WINDOW_MINUTES);
        List<Transaction> recent = transactionRepository.findRecentByAccount(accountId, windowStart);

        // Pattern 1 – >= 3 transactions >= $5,000 within 1 hour → HIGH
        long highValueCount = recent.stream()
                .filter(t -> t.getAmount().compareTo(SUSPICIOUS_AMOUNT) >= 0)
                .count();
        if (highValueCount >= SUSPICIOUS_COUNT) {
            alerts.add(FraudAlertDTO.builder()
                    .accountId(accountId)
                    .alertType("HIGH_VALUE_FREQUENCY")
                    .severity("HIGH")
                    .transactionCount((int) highValueCount)
                    .detectedAt(LocalDateTime.now())
                    .description(highValueCount + " transactions >= $5,000 within 1 hour")
                    .build());
        }

        // Pattern 2 – >= 10 transactions within 1 hour → MEDIUM (velocity)
        if (recent.size() >= VELOCITY_COUNT) {
            alerts.add(FraudAlertDTO.builder()
                    .accountId(accountId)
                    .alertType("HIGH_VELOCITY")
                    .severity("MEDIUM")
                    .transactionCount(recent.size())
                    .detectedAt(LocalDateTime.now())
                    .description(recent.size() + " transactions within 1 hour")
                    .build());
        }

        // Pattern 3 – single transaction >= $50,000 → HIGH
        recent.stream()
                .filter(t -> t.getAmount().compareTo(HIGH_VALUE_THRESHOLD) >= 0)
                .forEach(t -> alerts.add(FraudAlertDTO.builder()
                        .accountId(accountId)
                        .alertType("LARGE_SINGLE_TRANSACTION")
                        .severity("HIGH")
                        .suspiciousAmount(t.getAmount())
                        .transactionCount(1)
                        .detectedAt(LocalDateTime.now())
                        .description("Single transaction of $" + t.getAmount())
                        .build()));

        return alerts;
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    public TransactionDTO toDTO(Transaction t) {
        return TransactionDTO.builder()
                .id(t.getId())
                .transactionRef(t.getTransactionRef())
                .sourceAccountId(t.getSourceAccountId())
                .destinationAccountId(t.getDestinationAccountId())
                .type(t.getType())
                .amount(t.getAmount())
                .status(t.getStatus())
                .description(t.getDescription())
                .timestamp(t.getTimestamp())
                .build();
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }

    private String generateRef() {
        return "TXN-" + System.currentTimeMillis();
    }

    private boolean isCreditType(TransactionType type) {
        return type == TransactionType.DEPOSIT || type == TransactionType.INTEREST;
    }
}
