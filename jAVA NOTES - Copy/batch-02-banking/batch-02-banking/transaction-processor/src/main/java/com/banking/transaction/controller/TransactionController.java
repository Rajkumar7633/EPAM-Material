package com.banking.transaction.controller;

import com.banking.transaction.dto.FraudAlertDTO;
import com.banking.transaction.dto.TransactionDTO;
import com.banking.transaction.dto.TransactionStatsDTO;
import com.banking.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getAll() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionDTO>> getByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getByAccountId(accountId));
    }

    @GetMapping("/account/{accountId}/range")
    public ResponseEntity<List<TransactionDTO>> getByDateRange(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(transactionService.getByDateRange(accountId, from, to));
    }

    @PostMapping
    public ResponseEntity<TransactionDTO> create(@Valid @RequestBody TransactionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransaction(dto));
    }

    @GetMapping("/account/{accountId}/stats")
    public ResponseEntity<TransactionStatsDTO> getStats(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getAccountStats(accountId));
    }

    @GetMapping("/account/{accountId}/monthly-trend")
    public ResponseEntity<Map<String, BigDecimal>> getMonthlyTrend(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getMonthlyTrend(accountId));
    }

    @GetMapping("/account/{accountId}/category-breakdown")
    public ResponseEntity<Map<String, BigDecimal>> getCategoryBreakdown(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getCategoryBreakdown(accountId));
    }

    @GetMapping("/account/{accountId}/fraud-detection")
    public ResponseEntity<List<FraudAlertDTO>> detectFraud(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.detectFraud(accountId));
    }
}
