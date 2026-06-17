package com.banking.account.service;

import com.banking.account.dto.TransactionDTO;
import com.banking.account.entity.*;
import com.banking.account.exception.*;
import com.banking.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountOperationService {

    private final AccountRepository accountRepository;

    @Transactional
    public TransactionDTO deposit(Long accountId, BigDecimal amount) {
        validateAmount(amount);
        AbstractAccount account = findActive(accountId);
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        return buildTxn(accountId, "DEPOSIT", amount, "Deposit of " + amount);
    }

    @Transactional
    public TransactionDTO withdraw(Long accountId, BigDecimal amount) {
        validateAmount(amount);
        AbstractAccount account = findActive(accountId);

        if (!account.isEligibleForWithdrawal(amount)) {
            if (account instanceof CheckingAccount) {
                throw new OverdraftLimitExceededException(
                        "Amount exceeds balance + overdraft limit. Available: "
                        + account.getBalance().add(((CheckingAccount) account).getOverdraftLimit()));
            }
            throw new InsufficientFundsException(account.getBalance(), amount);
        }

        account.setBalance(account.getBalance().subtract(amount));

        if (account instanceof SavingsAccount) {
            SavingsAccount sa = (SavingsAccount) account;
            sa.setWithdrawalsThisMonth(sa.getWithdrawalsThisMonth() + 1);
        } else if (account instanceof CheckingAccount) {
            CheckingAccount ca = (CheckingAccount) account;
            ca.setTransactionsToday(ca.getTransactionsToday() + 1);
        }

        accountRepository.save(account);
        return buildTxn(accountId, "WITHDRAWAL", amount, "Withdrawal of " + amount);
    }

    @Transactional
    public TransactionDTO transfer(Long fromId, Long toId, BigDecimal amount) {
        validateAmount(amount);
        if (fromId.equals(toId))
            throw new AccountOperationException("Cannot transfer to the same account");

        AbstractAccount from = findActive(fromId);
        AbstractAccount to   = findActive(toId);

        if (!from.isEligibleForWithdrawal(amount))
            throw new InsufficientFundsException(from.getBalance(), amount);

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        if (from instanceof SavingsAccount) {
            SavingsAccount sa = (SavingsAccount) from;
            sa.setWithdrawalsThisMonth(sa.getWithdrawalsThisMonth() + 1);
        } else if (from instanceof CheckingAccount) {
            CheckingAccount ca = (CheckingAccount) from;
            ca.setTransactionsToday(ca.getTransactionsToday() + 1);
        }

        accountRepository.save(from);
        accountRepository.save(to);
        return buildTxn(fromId, "TRANSFER", amount, "Transfer of " + amount + " to account " + toId);
    }

    @Transactional
    public TransactionDTO applyInterest(Long accountId) {
        AbstractAccount account = findActive(accountId);
        if (!(account instanceof SavingsAccount))
            throw new AccountOperationException("Interest can only be applied to savings accounts");

        SavingsAccount sa = (SavingsAccount) account;
        BigDecimal interest = sa.calculateInterest();
        sa.setBalance(sa.getBalance().add(interest));
        sa.setLastInterestCalculationDate(LocalDate.now());
        accountRepository.save(sa);
        return buildTxn(accountId, "INTEREST", interest, "Interest applied: " + interest);
    }

    @Transactional
    public void suspendAccount(Long accountId) {
        AbstractAccount account = findById(accountId);
        if (account.getStatus() == AccountStatus.CLOSED)
            throw new AccountOperationException("Cannot suspend a closed account");
        account.setStatus(AccountStatus.SUSPENDED);
        accountRepository.save(account);
    }

    @Transactional
    public void reopenAccount(Long accountId) {
        AbstractAccount account = findById(accountId);
        if (account.getStatus() == AccountStatus.CLOSED)
            throw new AccountOperationException("Cannot reopen a closed account");
        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);
    }

    @Transactional
    public void closeAccount(Long accountId) {
        AbstractAccount account = findById(accountId);
        if (account.getStatus() == AccountStatus.CLOSED)
            throw new AccountOperationException("Account is already closed");
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private AbstractAccount findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private AbstractAccount findActive(Long id) {
        AbstractAccount account = findById(id);
        if (account.getStatus() != AccountStatus.ACTIVE)
            throw new AccountOperationException("Account is not active. Status: " + account.getStatus());
        return account;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new AccountOperationException("Amount must be positive");
    }

    private TransactionDTO buildTxn(Long accountId, String type, BigDecimal amount, String description) {
        return TransactionDTO.builder()
                .transactionId(UUID.randomUUID().toString())
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .status("SUCCESS")
                .timestamp(LocalDateTime.now())
                .description(description)
                .build();
    }
}
