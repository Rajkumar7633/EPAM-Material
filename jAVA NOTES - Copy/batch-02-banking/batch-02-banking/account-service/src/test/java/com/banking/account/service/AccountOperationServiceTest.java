package com.banking.account.service;

import com.banking.account.dto.TransactionDTO;
import com.banking.account.entity.*;
import com.banking.account.exception.*;
import com.banking.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountOperationServiceTest {

    @Mock AccountRepository accountRepository;
    @InjectMocks AccountOperationService accountOperationService;

    private SavingsAccount savings;
    private CheckingAccount checking;

    @BeforeEach
    void setUp() {
        savings = new SavingsAccount();
        savings.setId(1L);
        savings.setBalance(new BigDecimal("1000.00"));
        savings.setStatus(AccountStatus.ACTIVE);
        savings.setMinBalance(new BigDecimal("100.00"));
        savings.setMonthlyWithdrawalLimit(6);
        savings.setWithdrawalsThisMonth(0);

        checking = new CheckingAccount();
        checking.setId(2L);
        checking.setBalance(new BigDecimal("500.00"));
        checking.setStatus(AccountStatus.ACTIVE);
        checking.setOverdraftLimit(new BigDecimal("200.00"));
        checking.setTransactionLimit(50);
        checking.setTransactionsToday(0);
    }

    @Test
    void deposit_increasesBalance() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.save(any())).thenReturn(savings);

        TransactionDTO txn = accountOperationService.deposit(1L, new BigDecimal("500.00"));
        assertThat(txn.getType()).isEqualTo("DEPOSIT");
        assertThat(savings.getBalance()).isEqualByComparingTo("1500.00");
    }

    @Test
    void deposit_negativeAmount_throws() {
        assertThatThrownBy(() -> accountOperationService.deposit(1L, new BigDecimal("-100.00")))
                .isInstanceOf(AccountOperationException.class);
    }

    @Test
    void withdraw_savingsAccount_success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.save(any())).thenReturn(savings);

        accountOperationService.withdraw(1L, new BigDecimal("500.00"));
        assertThat(savings.getBalance()).isEqualByComparingTo("500.00");
        assertThat(savings.getWithdrawalsThisMonth()).isEqualTo(1);
    }

    @Test
    void withdraw_insufficientFunds_throws() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        // amount > balance - minBalance
        assertThatThrownBy(() -> accountOperationService.withdraw(1L, new BigDecimal("950.00")))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void withdraw_checkingWithinOverdraft_success() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(checking));
        when(accountRepository.save(any())).thenReturn(checking);

        accountOperationService.withdraw(2L, new BigDecimal("600.00"));
        assertThat(checking.getBalance()).isEqualByComparingTo("-100.00");
    }

    @Test
    void withdraw_checkingExceedsOverdraft_throws() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(checking));
        assertThatThrownBy(() -> accountOperationService.withdraw(2L, new BigDecimal("800.00")))
                .isInstanceOf(OverdraftLimitExceededException.class);
    }

    @Test
    void transfer_movesBalanceBetweenAccounts() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(checking));
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        accountOperationService.transfer(1L, 2L, new BigDecimal("200.00"));
        assertThat(savings.getBalance()).isEqualByComparingTo("800.00");
        assertThat(checking.getBalance()).isEqualByComparingTo("700.00");
    }

    @Test
    void transfer_sameAccount_throws() {
        assertThatThrownBy(() -> accountOperationService.transfer(1L, 1L, new BigDecimal("100.00")))
                .isInstanceOf(AccountOperationException.class);
    }

    @Test
    void applyInterest_savingsAccount_addsInterest() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.save(any())).thenReturn(savings);

        savings.setInterestRate(new BigDecimal("3.5"));
        BigDecimal before = savings.getBalance();
        accountOperationService.applyInterest(1L);
        assertThat(savings.getBalance()).isGreaterThan(before);
    }

    @Test
    void applyInterest_checkingAccount_throws() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(checking));
        assertThatThrownBy(() -> accountOperationService.applyInterest(2L))
                .isInstanceOf(AccountOperationException.class);
    }

    @Test
    void suspendAccount_setsStatusSuspended() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.save(any())).thenReturn(savings);

        accountOperationService.suspendAccount(1L);
        assertThat(savings.getStatus()).isEqualTo(AccountStatus.SUSPENDED);
    }

    @Test
    void closeAccount_setsBalanceZeroAndStatusClosed() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(accountRepository.save(any())).thenReturn(savings);

        accountOperationService.closeAccount(1L);
        assertThat(savings.getStatus()).isEqualTo(AccountStatus.CLOSED);
        assertThat(savings.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
