package com.banking.transaction.service;

import com.banking.transaction.dto.StatementDTO;
import com.banking.transaction.entity.Statement;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.entity.TransactionStatus;
import com.banking.transaction.repository.StatementRepository;
import com.banking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatementServiceTest {

    @Mock StatementRepository   statementRepository;
    @Mock TransactionRepository transactionRepository;
    @Mock TransactionService    transactionService;

    @InjectMocks StatementService statementService;

    private Statement existingStatement;
    private Transaction depositTxn;
    private Transaction withdrawalTxn;

    @BeforeEach
    void setUp() {
        existingStatement = Statement.builder()
                .id(1L).accountId(1L)
                .periodStart(LocalDate.of(2025, 1, 1))
                .periodEnd(LocalDate.of(2025, 1, 31))
                .openingBalance(BigDecimal.ZERO)
                .closingBalance(new BigDecimal("700.00"))
                .totalCredits(new BigDecimal("1000.00"))
                .totalDebits(new BigDecimal("300.00"))
                .transactionCount(2)
                .build();

        depositTxn = Transaction.builder()
                .id(1L).sourceAccountId(1L)
                .type(TransactionType.DEPOSIT).amount(new BigDecimal("1000.00"))
                .status(TransactionStatus.COMPLETED)
                .timestamp(LocalDateTime.of(2025, 1, 15, 10, 0)).build();

        withdrawalTxn = Transaction.builder()
                .id(2L).sourceAccountId(1L)
                .type(TransactionType.WITHDRAWAL).amount(new BigDecimal("300.00"))
                .status(TransactionStatus.COMPLETED)
                .timestamp(LocalDateTime.of(2025, 1, 20, 14, 0)).build();
    }

    @Test
    void generateMonthly_existingStatement_returnsExisting() {
        when(statementRepository.findByAccountIdAndPeriodStartAndPeriodEnd(
                eq(1L), eq(LocalDate.of(2025, 1, 1)), eq(LocalDate.of(2025, 1, 31))))
                .thenReturn(Optional.of(existingStatement));
        when(transactionRepository.findByAccountIdAndDateRange(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(transactionService.toDTO(any())).thenReturn(null);

        StatementDTO result = statementService.generateMonthly(1L, 2025, 1);
        assertThat(result.getTotalCredits()).isEqualByComparingTo("1000.00");
        assertThat(result.getTotalDebits()).isEqualByComparingTo("300.00");
        verify(statementRepository, never()).save(any());
    }

    @Test
    void generateMonthly_newStatement_buildsAndSaves() {
        when(statementRepository.findByAccountIdAndPeriodStartAndPeriodEnd(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(transactionRepository.findByAccountIdAndDateRange(any(), any(), any()))
                .thenReturn(Arrays.asList(depositTxn, withdrawalTxn));
        when(statementRepository.save(any())).thenReturn(existingStatement);
        when(transactionRepository.findByAccountIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(Arrays.asList(depositTxn, withdrawalTxn));
        when(transactionService.toDTO(any())).thenReturn(null);

        StatementDTO result = statementService.generateMonthly(1L, 2025, 1);
        assertThat(result).isNotNull();
        verify(statementRepository).save(any());
    }

    @Test
    void generateAnnual_returnsStatementForFullYear() {
        Statement annual = Statement.builder()
                .id(2L).accountId(1L)
                .periodStart(LocalDate.of(2025, 1, 1))
                .periodEnd(LocalDate.of(2025, 12, 31))
                .totalCredits(new BigDecimal("5000.00"))
                .totalDebits(new BigDecimal("2000.00"))
                .transactionCount(10).build();

        when(statementRepository.findByAccountIdAndPeriodStartAndPeriodEnd(
                eq(1L), eq(LocalDate.of(2025, 1, 1)), eq(LocalDate.of(2025, 12, 31))))
                .thenReturn(Optional.of(annual));
        when(transactionRepository.findByAccountIdAndDateRange(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        StatementDTO result = statementService.generateAnnual(1L, 2025);
        assertThat(result.getPeriodStart()).isEqualTo(LocalDate.of(2025, 1, 1));
        assertThat(result.getPeriodEnd()).isEqualTo(LocalDate.of(2025, 12, 31));
    }
}
