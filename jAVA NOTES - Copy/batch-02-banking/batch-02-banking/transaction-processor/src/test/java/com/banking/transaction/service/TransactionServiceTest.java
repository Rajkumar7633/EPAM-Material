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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @InjectMocks TransactionService transactionService;

    private Transaction deposit;
    private Transaction withdrawal;
    private Transaction transfer;

    @BeforeEach
    void setUp() {
        deposit = Transaction.builder()
                .id(1L).transactionRef("TXN-001").sourceAccountId(1L)
                .type(TransactionType.DEPOSIT).amount(new BigDecimal("1000.00"))
                .status(TransactionStatus.COMPLETED).timestamp(LocalDateTime.now().minusDays(1))
                .build();

        withdrawal = Transaction.builder()
                .id(2L).transactionRef("TXN-002").sourceAccountId(1L)
                .type(TransactionType.WITHDRAWAL).amount(new BigDecimal("300.00"))
                .status(TransactionStatus.COMPLETED).timestamp(LocalDateTime.now().minusDays(1))
                .build();

        transfer = Transaction.builder()
                .id(3L).transactionRef("TXN-003").sourceAccountId(1L).destinationAccountId(2L)
                .type(TransactionType.TRANSFER).amount(new BigDecimal("200.00"))
                .status(TransactionStatus.COMPLETED).timestamp(LocalDateTime.now().minusDays(1))
                .build();
    }

    @Test
    void getAllTransactions_returnsMappedList() {
        when(transactionRepository.findAll()).thenReturn(Arrays.asList(deposit, withdrawal));
        List<TransactionDTO> result = transactionService.getAllTransactions();
        assertThat(result).hasSize(2);
    }

    @Test
    void getById_found_returnsDTO() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(deposit));
        TransactionDTO dto = transactionService.getById(1L);
        assertThat(dto.getTransactionRef()).isEqualTo("TXN-001");
    }

    @Test
    void getById_notFound_throws() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> transactionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createTransaction_validAmount_savesAndCompletes() {
        Transaction pending = Transaction.builder()
                .id(4L).transactionRef("TXN-004").sourceAccountId(1L)
                .type(TransactionType.DEPOSIT).amount(new BigDecimal("500.00"))
                .status(TransactionStatus.PENDING).build();

        when(transactionRepository.save(any())).thenReturn(pending);

        TransactionDTO dto = TransactionDTO.builder()
                .sourceAccountId(1L).type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500.00")).build();

        TransactionDTO result = transactionService.createTransaction(dto);
        assertThat(result).isNotNull();
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void createTransaction_zeroAmount_throws() {
        TransactionDTO dto = TransactionDTO.builder()
                .sourceAccountId(1L).type(TransactionType.DEPOSIT)
                .amount(BigDecimal.ZERO).build();
        assertThatThrownBy(() -> transactionService.createTransaction(dto))
                .isInstanceOf(TransactionProcessingException.class);
    }

    @Test
    void getAccountStats_groupsByTypeAndSums() {
        when(transactionRepository.findByAccountId(1L))
                .thenReturn(Arrays.asList(deposit, withdrawal, transfer));

        TransactionStatsDTO stats = transactionService.getAccountStats(1L);
        assertThat(stats.getTotalCount()).isEqualTo(3);
        assertThat(stats.getTotalAmount()).isEqualByComparingTo("1500.00");
        assertThat(stats.getCountByType()).containsKeys("DEPOSIT", "WITHDRAWAL", "TRANSFER");
    }

    @Test
    void getMonthlyTrend_groupsByYearMonth() {
        when(transactionRepository.findByAccountId(1L))
                .thenReturn(Arrays.asList(deposit, withdrawal));

        Map<String, BigDecimal> trend = transactionService.getMonthlyTrend(1L);
        assertThat(trend).isNotEmpty();
    }

    @Test
    void getCategoryBreakdown_splitsCreditAndDebit() {
        when(transactionRepository.findByAccountId(1L))
                .thenReturn(Arrays.asList(deposit, withdrawal));

        Map<String, BigDecimal> breakdown = transactionService.getCategoryBreakdown(1L);
        assertThat(breakdown).containsKeys("CREDIT", "DEBIT");
        assertThat(breakdown.get("CREDIT")).isEqualByComparingTo("1000.00");
        assertThat(breakdown.get("DEBIT")).isEqualByComparingTo("300.00");
    }

    @Test
    void detectFraud_highVelocity_returnsMediumAlert() {
        // 10 transactions within the fraud window
        List<Transaction> recent = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            recent.add(Transaction.builder()
                    .id((long) i).sourceAccountId(1L)
                    .type(TransactionType.WITHDRAWAL).amount(new BigDecimal("100.00"))
                    .timestamp(LocalDateTime.now().minusMinutes(10)).build());
        }
        when(transactionRepository.findRecentByAccount(eq(1L), any())).thenReturn(recent);

        List<FraudAlertDTO> alerts = transactionService.detectFraud(1L);
        assertThat(alerts).anyMatch(a -> "MEDIUM".equals(a.getSeverity())
                && "HIGH_VELOCITY".equals(a.getAlertType()));
    }

    @Test
    void detectFraud_largeSingleTransaction_returnsHighAlert() {
        List<Transaction> recent = Collections.singletonList(
                Transaction.builder().id(1L).sourceAccountId(1L)
                        .type(TransactionType.WITHDRAWAL).amount(new BigDecimal("60000.00"))
                        .timestamp(LocalDateTime.now().minusMinutes(5)).build());

        when(transactionRepository.findRecentByAccount(eq(1L), any())).thenReturn(recent);

        List<FraudAlertDTO> alerts = transactionService.detectFraud(1L);
        assertThat(alerts).anyMatch(a -> "HIGH".equals(a.getSeverity())
                && "LARGE_SINGLE_TRANSACTION".equals(a.getAlertType()));
    }
}
