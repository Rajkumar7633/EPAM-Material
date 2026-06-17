package com.banking.account.service;

import com.banking.account.dto.*;
import com.banking.account.entity.*;
import com.banking.account.exception.ResourceNotFoundException;
import com.banking.account.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository           accountRepository;
    private final SavingsAccountRepository    savingsAccountRepository;
    private final CheckingAccountRepository   checkingAccountRepository;
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AccountHolderRepository     accountHolderRepository;

    // ── CRUD ──────────────────────────────────────────────────────────────

    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AccountDTO getAccountById(Long id) {
        return toDTO(findById(id));
    }

    @Transactional
    public AccountDTO createAccount(Long holderId, AccountDTO dto) {
        AccountHolder holder = accountHolderRepository.findById(holderId)
                .orElseThrow(() -> new ResourceNotFoundException("AccountHolder", holderId));
        return toDTO(accountRepository.save(buildAccount(dto, holder)));
    }

    @Transactional
    public AccountDTO updateAccount(Long id, AccountDTO dto) {
        AbstractAccount account = findById(id);
        account.setBalance(dto.getBalance());
        return toDTO(accountRepository.save(account));
    }

    // ── Filtered queries ──────────────────────────────────────────────────

    public List<AccountDTO> getAccountsByType(String accountType) {
        return accountRepository.findAll().stream()
                .filter(a -> a.getAccountType() != null &&
                        a.getAccountType().name().equalsIgnoreCase(accountType))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AccountDTO> getAccountsByStatus(AccountStatus status) {
        return accountRepository.findByStatus(status).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AccountDTO> getAccountsSortedByBalance() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(AbstractAccount::getBalance).reversed())
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── Stream aggregations ───────────────────────────────────────────────

    // groupingBy + reducing → total balance per account type
    public Map<String, BigDecimal> getTotalAssetsByType() {
        return accountRepository.findAll().stream()
                .filter(a -> a.getAccountType() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getAccountType().name(),
                        Collectors.reducing(BigDecimal.ZERO, AbstractAccount::getBalance, BigDecimal::add)
                ));
    }

    // groupingBy + averagingDouble → average balance per type
    public Map<String, Double> getAverageBalanceByType() {
        return accountRepository.findAll().stream()
                .filter(a -> a.getAccountType() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getAccountType().name(),
                        Collectors.averagingDouble(a -> a.getBalance().doubleValue())
                ));
    }

    // filter + sorted + limit
    public List<AccountDTO> getHighNetWorthCustomers(BigDecimal minBalance, int limit) {
        return accountRepository.findAll().stream()
                .filter(a -> a.getBalance().compareTo(minBalance) >= 0)
                .sorted(Comparator.comparing(AbstractAccount::getBalance).reversed())
                .limit(limit)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // filter by account count
    public List<AccountHolderDTO> getAccountHoldersByAccountCount(int minCount) {
        return accountHolderRepository.findAll().stream()
                .filter(ah -> ah.getAccounts().size() >= minCount)
                .map(this::toHolderDTO)
                .collect(Collectors.toList());
    }

    // reduce → sum 12 monthly interest amounts
    public BigDecimal calculateTotalInterestEarned(Long accountId) {
        AbstractAccount account = findById(accountId);
        if (!(account instanceof SavingsAccount)) return BigDecimal.ZERO;
        SavingsAccount sa = (SavingsAccount) account;
        return IntStream.range(0, 12)
                .mapToObj(i -> sa.calculateInterest())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public PortfolioMetricsDTO calculatePortfolioMetrics(Long accountId) {
        InvestmentAccount account = investmentAccountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("InvestmentAccount", accountId));

        BigDecimal totalValue = account.getInvestmentPortfolio().stream()
                .map(Investment::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal profitLoss = totalValue.subtract(account.getTotalInvested());

        double plPct = account.getTotalInvested().compareTo(BigDecimal.ZERO) == 0 ? 0.0
                : profitLoss.divide(account.getTotalInvested(), 4, RoundingMode.HALF_UP).doubleValue() * 100;

        long uniqueSymbols = account.getInvestmentPortfolio().stream()
                .map(Investment::getSymbol).distinct().count();
        int holdings = account.getInvestmentPortfolio().size();

        return PortfolioMetricsDTO.builder()
                .accountId(accountId)
                .totalValue(totalValue)
                .totalInvested(account.getTotalInvested())
                .profitLoss(profitLoss)
                .profitLossPercentage(plPct)
                .numberOfHoldings(holdings)
                .riskProfile(account.getRiskProfile().name())
                .diversificationScore(holdings == 0 ? 0.0 : (double) uniqueSymbols / holdings * 100)
                .build();
    }

    // filter savings accounts where balance - minBalance <= threshold
    public List<AccountDTO> getAccountsNearingMinimumBalance(BigDecimal threshold) {
        return accountRepository.findAll().stream()
                .filter(a -> a instanceof SavingsAccount)
                .map(a -> (SavingsAccount) a)
                .filter(sa -> sa.getBalance().subtract(sa.getMinimumBalance()).compareTo(threshold) <= 0)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // groupingBy holderId → sum balances → sort desc
    public List<CustomerWorthDTO> getMostValuableCustomers() {
        return accountRepository.findAll().stream()
                .collect(Collectors.groupingBy(a -> a.getAccountHolder().getId()))
                .entrySet().stream()
                .map(e -> {
                    AccountHolder h = e.getValue().get(0).getAccountHolder();
                    BigDecimal total = e.getValue().stream()
                            .map(AbstractAccount::getBalance)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return CustomerWorthDTO.builder()
                            .accountHolderId(h.getId())
                            .fullName(h.getFirstName() + " " + h.getLastName())
                            .email(h.getEmail())
                            .totalBalance(total)
                            .accountCount(e.getValue().size())
                            .segment(toSegment(total))
                            .build();
                })
                .sorted(Comparator.comparing(CustomerWorthDTO::getTotalBalance).reversed())
                .collect(Collectors.toList());
    }

    // filter by last updated before cutoff
    public List<AccountDTO> getInactiveAccounts(int daysThreshold) {
        java.time.LocalDateTime cutoff = java.time.LocalDateTime.now().minusDays(daysThreshold);
        return accountRepository.findAll().stream()
                .filter(a -> a.getUpdatedAt() != null && a.getUpdatedAt().isBefore(cutoff))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // apply interest to every active savings account
    @Transactional
    public void distributeInterestToAllSavingsAccounts() {
        savingsAccountRepository.findAll().stream()
                .filter(sa -> sa.getStatus() == AccountStatus.ACTIVE)
                .forEach(sa -> {
                    sa.setBalance(sa.getBalance().add(sa.calculateInterest()));
                    sa.setLastInterestCalculationDate(LocalDate.now());
                    savingsAccountRepository.save(sa);
                });
    }

    // deduct maintenance fee from every active checking account
    @Transactional
    public void chargeMonthlyFeesToCheckingAccounts() {
        checkingAccountRepository.findAll().stream()
                .filter(ca -> ca.getStatus() == AccountStatus.ACTIVE)
                .forEach(ca -> {
                    ca.setBalance(ca.getBalance().subtract(ca.getMonthlyMaintenanceFee()));
                    ca.setLastFeeChargeDate(LocalDate.now());
                    checkingAccountRepository.save(ca);
                });
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    public AccountDTO toDTO(AbstractAccount a) {
        AccountDTO.AccountDTOBuilder b = AccountDTO.builder()
                .id(a.getId())
                .accountNumber(a.getAccountNumber())
                .balance(a.getBalance())
                .status(a.getStatus())
                .accountType(a.getAccountType())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt());

        if (a.getAccountHolder() != null) {
            b.accountHolderId(a.getAccountHolder().getId())
             .accountHolderName(a.getAccountHolder().getFirstName() + " " + a.getAccountHolder().getLastName());
        }
        if (a instanceof SavingsAccount) {
            SavingsAccount sa = (SavingsAccount) a;
            b.interestRate(sa.getInterestRate())
             .minBalance(sa.getMinBalance())
             .monthlyWithdrawalLimit(sa.getMonthlyWithdrawalLimit())
             .withdrawalsThisMonth(sa.getWithdrawalsThisMonth());
        } else if (a instanceof CheckingAccount) {
            CheckingAccount ca = (CheckingAccount) a;
            b.monthlyMaintenanceFee(ca.getMonthlyMaintenanceFee())
             .overdraftLimit(ca.getOverdraftLimit())
             .transactionLimit(ca.getTransactionLimit())
             .transactionsToday(ca.getTransactionsToday());
        } else if (a instanceof InvestmentAccount) {
            InvestmentAccount ia = (InvestmentAccount) a;
            b.riskProfile(ia.getRiskProfile().name())
             .portfolioValue(ia.getPortfolioValue())
             .totalInvested(ia.getTotalInvested());
        }
        return b.build();
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private AbstractAccount findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private AbstractAccount buildAccount(AccountDTO dto, AccountHolder holder) {
        switch (dto.getAccountType()) {
            case SAVINGS: {
                SavingsAccount sa = new SavingsAccount();
                sa.setAccountHolder(holder);
                sa.setAccountNumber(generateAccountNumber());
                sa.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);
                if (dto.getInterestRate() != null)          sa.setInterestRate(dto.getInterestRate());
                if (dto.getMinBalance() != null)             sa.setMinBalance(dto.getMinBalance());
                if (dto.getMonthlyWithdrawalLimit() != null) sa.setMonthlyWithdrawalLimit(dto.getMonthlyWithdrawalLimit());
                return sa;
            }
            case CHECKING: {
                CheckingAccount ca = new CheckingAccount();
                ca.setAccountHolder(holder);
                ca.setAccountNumber(generateAccountNumber());
                ca.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);
                if (dto.getOverdraftLimit() != null)        ca.setOverdraftLimit(dto.getOverdraftLimit());
                if (dto.getMonthlyMaintenanceFee() != null) ca.setMonthlyMaintenanceFee(dto.getMonthlyMaintenanceFee());
                return ca;
            }
            default: {
                InvestmentAccount ia = new InvestmentAccount();
                ia.setAccountHolder(holder);
                ia.setAccountNumber(generateAccountNumber());
                ia.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);
                if (dto.getRiskProfile() != null) ia.setRiskProfile(RiskProfile.valueOf(dto.getRiskProfile()));
                return ia;
            }
        }
    }

    private AccountHolderDTO toHolderDTO(AccountHolder ah) {
        return AccountHolderDTO.builder()
                .id(ah.getId())
                .firstName(ah.getFirstName())
                .lastName(ah.getLastName())
                .email(ah.getEmail())
                .build();
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }

    private String toSegment(BigDecimal total) {
        if (total.compareTo(new BigDecimal("1000000")) >= 0) return "PLATINUM";
        if (total.compareTo(new BigDecimal("100000"))  >= 0) return "GOLD";
        if (total.compareTo(new BigDecimal("10000"))   >= 0) return "SILVER";
        return "STANDARD";
    }
}
