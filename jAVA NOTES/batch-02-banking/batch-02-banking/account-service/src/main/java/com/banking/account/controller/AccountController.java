package com.banking.account.controller;

import com.banking.account.dto.*;
import com.banking.account.entity.AccountStatus;
import com.banking.account.service.AccountOperationService;
import com.banking.account.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService          accountService;
    private final AccountOperationService accountOperationService;

    // ── CRUD ──────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @PostMapping("/holder/{holderId}")
    public ResponseEntity<AccountDTO> createAccount(@PathVariable Long holderId,
                                                    @RequestBody AccountDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(holderId, dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> updateAccount(@PathVariable Long id,
                                                    @RequestBody AccountDTO dto) {
        return ResponseEntity.ok(accountService.updateAccount(id, dto));
    }

    // ── Filtered queries ──────────────────────────────────────────────────

    @GetMapping("/type/{type}")
    public ResponseEntity<List<AccountDTO>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(accountService.getAccountsByType(type));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<AccountDTO>> getByStatus(@PathVariable AccountStatus status) {
        return ResponseEntity.ok(accountService.getAccountsByStatus(status));
    }

    @GetMapping("/sorted-by-balance")
    public ResponseEntity<List<AccountDTO>> getSortedByBalance() {
        return ResponseEntity.ok(accountService.getAccountsSortedByBalance());
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<AccountDTO>> getInactive(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(accountService.getInactiveAccounts(days));
    }

    @GetMapping("/nearing-minimum")
    public ResponseEntity<List<AccountDTO>> getNearingMinimum(
            @RequestParam BigDecimal threshold) {
        return ResponseEntity.ok(accountService.getAccountsNearingMinimumBalance(threshold));
    }

    // ── Statistics ────────────────────────────────────────────────────────

    @GetMapping("/stats/total-assets-by-type")
    public ResponseEntity<Map<String, BigDecimal>> getTotalAssetsByType() {
        return ResponseEntity.ok(accountService.getTotalAssetsByType());
    }

    @GetMapping("/stats/average-balance-by-type")
    public ResponseEntity<Map<String, Double>> getAverageBalanceByType() {
        return ResponseEntity.ok(accountService.getAverageBalanceByType());
    }

    @GetMapping("/stats/high-net-worth")
    public ResponseEntity<List<AccountDTO>> getHighNetWorth(
            @RequestParam BigDecimal minBalance,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(accountService.getHighNetWorthCustomers(minBalance, limit));
    }

    @GetMapping("/stats/most-valuable-customers")
    public ResponseEntity<List<CustomerWorthDTO>> getMostValuableCustomers() {
        return ResponseEntity.ok(accountService.getMostValuableCustomers());
    }

    @GetMapping("/stats/holders-by-account-count")
    public ResponseEntity<List<AccountHolderDTO>> getHoldersByAccountCount(
            @RequestParam(defaultValue = "2") int minCount) {
        return ResponseEntity.ok(accountService.getAccountHoldersByAccountCount(minCount));
    }

    @GetMapping("/{id}/total-interest")
    public ResponseEntity<BigDecimal> getTotalInterest(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.calculateTotalInterestEarned(id));
    }

    @GetMapping("/{id}/portfolio-metrics")
    public ResponseEntity<PortfolioMetricsDTO> getPortfolioMetrics(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.calculatePortfolioMetrics(id));
    }

    // ── Operations ────────────────────────────────────────────────────────

    @PostMapping("/{id}/deposit")
    public ResponseEntity<TransactionDTO> deposit(@PathVariable Long id,
                                                  @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountOperationService.deposit(id, amount));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<TransactionDTO> withdraw(@PathVariable Long id,
                                                   @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountOperationService.withdraw(id, amount));
    }

    @PostMapping("/{fromId}/transfer/{toId}")
    public ResponseEntity<TransactionDTO> transfer(@PathVariable Long fromId,
                                                   @PathVariable Long toId,
                                                   @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountOperationService.transfer(fromId, toId, amount));
    }

    @PostMapping("/{id}/apply-interest")
    public ResponseEntity<TransactionDTO> applyInterest(@PathVariable Long id) {
        return ResponseEntity.ok(accountOperationService.applyInterest(id));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<Void> suspend(@PathVariable Long id) {
        accountOperationService.suspendAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reopen")
    public ResponseEntity<Void> reopen(@PathVariable Long id) {
        accountOperationService.reopenAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<Void> close(@PathVariable Long id) {
        accountOperationService.closeAccount(id);
        return ResponseEntity.noContent().build();
    }

    // ── Batch operations ──────────────────────────────────────────────────

    @PostMapping("/batch/distribute-interest")
    public ResponseEntity<Void> distributeInterest() {
        accountService.distributeInterestToAllSavingsAccounts();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch/charge-fees")
    public ResponseEntity<Void> chargeFees() {
        accountService.chargeMonthlyFeesToCheckingAccounts();
        return ResponseEntity.noContent().build();
    }
}
