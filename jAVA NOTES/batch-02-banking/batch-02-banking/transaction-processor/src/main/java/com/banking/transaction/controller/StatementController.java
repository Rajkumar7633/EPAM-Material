package com.banking.transaction.controller;

import com.banking.transaction.dto.StatementDTO;
import com.banking.transaction.service.StatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<StatementDTO>> getByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(statementService.getByAccountId(accountId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StatementDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(statementService.getById(id));
    }

    @PostMapping("/account/{accountId}/monthly")
    public ResponseEntity<StatementDTO> generateMonthly(
            @PathVariable Long accountId,
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(statementService.generateMonthly(accountId, year, month));
    }

    @PostMapping("/account/{accountId}/annual")
    public ResponseEntity<StatementDTO> generateAnnual(
            @PathVariable Long accountId,
            @RequestParam int year) {
        return ResponseEntity.ok(statementService.generateAnnual(accountId, year));
    }
}
