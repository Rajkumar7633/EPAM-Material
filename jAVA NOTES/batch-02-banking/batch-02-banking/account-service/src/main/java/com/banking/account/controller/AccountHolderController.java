package com.banking.account.controller;

import com.banking.account.dto.AccountHolderDTO;
import com.banking.account.service.AccountHolderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/holders")
@RequiredArgsConstructor
public class AccountHolderController {

    private final AccountHolderService accountHolderService;

    @GetMapping
    public ResponseEntity<List<AccountHolderDTO>> getAll() {
        return ResponseEntity.ok(accountHolderService.getAllAccountHolders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountHolderDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(accountHolderService.getAccountHolderById(id));
    }

    @PostMapping
    public ResponseEntity<AccountHolderDTO> create(@Valid @RequestBody AccountHolderDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountHolderService.createAccountHolder(dto));
    }

    @GetMapping("/age")
    public ResponseEntity<List<AccountHolderDTO>> getByAge(
            @RequestParam(defaultValue = "18") int minAge) {
        return ResponseEntity.ok(accountHolderService.getAccountHoldersByAge(minAge));
    }

    @GetMapping("/segmentation")
    public ResponseEntity<Map<String, List<AccountHolderDTO>>> getSegmentation() {
        return ResponseEntity.ok(accountHolderService.getCustomerSegmentation());
    }

    @GetMapping("/multi-account")
    public ResponseEntity<List<AccountHolderDTO>> getMultiAccount() {
        return ResponseEntity.ok(accountHolderService.getMultiAccountHolders());
    }
}
