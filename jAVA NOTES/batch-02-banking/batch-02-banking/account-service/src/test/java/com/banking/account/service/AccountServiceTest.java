package com.banking.account.service;

import com.banking.account.dto.AccountDTO;
import com.banking.account.dto.CustomerWorthDTO;
import com.banking.account.dto.PortfolioMetricsDTO;
import com.banking.account.entity.*;
import com.banking.account.exception.ResourceNotFoundException;
import com.banking.account.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository           accountRepository;
    @Mock SavingsAccountRepository    savingsAccountRepository;
    @Mock CheckingAccountRepository   checkingAccountRepository;
    @Mock InvestmentAccountRepository investmentAccountRepository;
    @Mock AccountHolderRepository     accountHolderRepository;

    @InjectMocks AccountService accountService;

    private AccountHolder holder;
    private SavingsAccount savings;
    private CheckingAccount checking;

    @BeforeEach
    void setUp() {
        holder = new AccountHolder();
        holder.setId(1L);
        holder.setFirstName("Alice");
        holder.setLastName("Jones");
        holder.setEmail("alice@example.com");

        savings = new SavingsAccount();
        savings.setId(1L);
        savings.setAccountNumber("ACC001");
        savings.setBalance(new BigDecimal("5000.00"));
        savings.setStatus(AccountStatus.ACTIVE);
        savings.setInterestRate(new BigDecimal("3.5"));
        savings.setMinBalance(new BigDecimal("100.00"));
        savings.setMonthlyWithdrawalLimit(6);
        savings.setWithdrawalsThisMonth(0);
        savings.setAccountHolder(holder);

        checking = new CheckingAccount();
        checking.setId(2L);
        checking.setAccountNumber("ACC002");
        checking.setBalance(new BigDecimal("2000.00"));
        checking.setStatus(AccountStatus.ACTIVE);
        checking.setOverdraftLimit(new BigDecimal("500.00"));
        checking.setAccountHolder(holder);
    }

    @Test
    void getAllAccounts_returnsMappedList() {
        when(accountRepository.findAll()).thenReturn(Arrays.asList(savings, checking));
        List<AccountDTO> result = accountService.getAllAccounts();
        assertThat(result).hasSize(2);
    }

    @Test
    void getAccountById_found_returnsDTO() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        AccountDTO dto = accountService.getAccountById(1L);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getBalance()).isEqualByComparingTo("5000.00");
    }

    @Test
    void getAccountById_notFound_throws() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> accountService.getAccountById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getTotalAssetsByType_groupsAndSums() {
        savings.setAccountType(AccountType.SAVINGS);
        checking.setAccountType(AccountType.CHECKING);
        when(accountRepository.findAll()).thenReturn(Arrays.asList(savings, checking));

        Map<String, BigDecimal> result = accountService.getTotalAssetsByType();
        assertThat(result).containsKey("SAVINGS");
        assertThat(result.get("SAVINGS")).isEqualByComparingTo("5000.00");
    }

    @Test
    void getAverageBalanceByType_groupsAndAverages() {
        savings.setAccountType(AccountType.SAVINGS);
        checking.setAccountType(AccountType.CHECKING);
        when(accountRepository.findAll()).thenReturn(Arrays.asList(savings, checking));

        Map<String, Double> result = accountService.getAverageBalanceByType();
        assertThat(result.get("SAVINGS")).isEqualTo(5000.0);
    }

    @Test
    void calculateTotalInterestEarned_sumsTwelveMonths() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        // monthly interest = 5000 * 3.5 / 1200 ≈ 14.58 → 12 months ≈ 175.00
        BigDecimal result = accountService.calculateTotalInterestEarned(1L);
        assertThat(result).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void calculateTotalInterestEarned_nonSavings_returnsZero() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(checking));
        assertThat(accountService.calculateTotalInterestEarned(2L)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getHighNetWorthCustomers_filtersAndLimits() {
        savings.setAccountType(AccountType.SAVINGS);
        when(accountRepository.findAll()).thenReturn(Arrays.asList(savings, checking));
        List<AccountDTO> result = accountService.getHighNetWorthCustomers(new BigDecimal("3000"), 5);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getBalance()).isGreaterThanOrEqualTo(new BigDecimal("3000"));
    }

    @Test
    void getMostValuableCustomers_groupsByHolder() {
        savings.setAccountType(AccountType.SAVINGS);
        checking.setAccountType(AccountType.CHECKING);
        when(accountRepository.findAll()).thenReturn(Arrays.asList(savings, checking));
        List<CustomerWorthDTO> result = accountService.getMostValuableCustomers();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTotalBalance()).isEqualByComparingTo("7000.00");
    }

    @Test
    void getAccountsNearingMinimumBalance_filtersCorrectly() {
        savings.setAccountType(AccountType.SAVINGS);
        savings.setBalance(new BigDecimal("150.00")); // 150 - 100 = 50 ≤ 100 threshold
        when(accountRepository.findAll()).thenReturn(Collections.singletonList(savings));
        List<AccountDTO> result = accountService.getAccountsNearingMinimumBalance(new BigDecimal("100.00"));
        assertThat(result).hasSize(1);
    }
}
