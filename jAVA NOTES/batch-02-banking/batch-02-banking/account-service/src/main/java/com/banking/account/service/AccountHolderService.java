package com.banking.account.service;

import com.banking.account.dto.AccountHolderDTO;
import com.banking.account.entity.AccountHolder;
import com.banking.account.exception.AccountOperationException;
import com.banking.account.exception.DuplicateResourceException;
import com.banking.account.exception.ResourceNotFoundException;
import com.banking.account.repository.AccountHolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountHolderService {

    private final AccountHolderRepository accountHolderRepository;

    public List<AccountHolderDTO> getAllAccountHolders() {
        return accountHolderRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AccountHolderDTO getAccountHolderById(Long id) {
        return toDTO(findById(id));
    }

    @Transactional
    public AccountHolderDTO createAccountHolder(AccountHolderDTO dto) {
        if (accountHolderRepository.existsByEmail(dto.getEmail()))
            throw new DuplicateResourceException("Email already registered: " + dto.getEmail());
        validateAdult(dto.getDateOfBirth());

        AccountHolder holder = AccountHolder.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .dateOfBirth(dto.getDateOfBirth())
                .address(dto.getAddress())
                .accountType(dto.getAccountType())
                .build();

        return toDTO(accountHolderRepository.save(holder));
    }

    // filter by minimum age using stream
    public List<AccountHolderDTO> getAccountHoldersByAge(int minAge) {
        return accountHolderRepository.findAll().stream()
                .filter(ah -> ah.getDateOfBirth() != null &&
                        Period.between(ah.getDateOfBirth(), LocalDate.now()).getYears() >= minAge)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // groupingBy accountType → customer segmentation
    public Map<String, List<AccountHolderDTO>> getCustomerSegmentation() {
        return accountHolderRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        ah -> ah.getAccountType() != null ? ah.getAccountType() : "UNKNOWN",
                        Collectors.mapping(this::toDTO, Collectors.toList())
                ));
    }

    // filter holders with more than one account
    public List<AccountHolderDTO> getMultiAccountHolders() {
        return accountHolderRepository.findAll().stream()
                .filter(ah -> ah.getAccounts().size() > 1)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    public AccountHolderDTO toDTO(AccountHolder ah) {
        return AccountHolderDTO.builder()
                .id(ah.getId())
                .firstName(ah.getFirstName())
                .lastName(ah.getLastName())
                .email(ah.getEmail())
                .phoneNumber(ah.getPhoneNumber())
                .dateOfBirth(ah.getDateOfBirth())
                .address(ah.getAddress())
                .accountType(ah.getAccountType())
                .createdAt(ah.getCreatedAt())
                .build();
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private AccountHolder findById(Long id) {
        return accountHolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccountHolder", id));
    }

    private void validateAdult(LocalDate dob) {
        if (dob != null && Period.between(dob, LocalDate.now()).getYears() < 18)
            throw new AccountOperationException("Account holder must be at least 18 years old");
    }
}
