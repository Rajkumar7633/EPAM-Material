package com.banking.account.service;

import com.banking.account.dto.AccountHolderDTO;
import com.banking.account.entity.AccountHolder;
import com.banking.account.exception.DuplicateResourceException;
import com.banking.account.repository.AccountHolderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountHolderServiceTest {

    @Mock AccountHolderRepository accountHolderRepository;
    @InjectMocks AccountHolderService accountHolderService;

    private AccountHolder individual;
    private AccountHolder corporate;

    @BeforeEach
    void setUp() {
        individual = AccountHolder.builder()
                .id(1L).firstName("Alice").lastName("Jones")
                .email("alice@test.com").dateOfBirth(LocalDate.of(1985, 1, 1))
                .accountType("Individual").build();

        corporate = AccountHolder.builder()
                .id(2L).firstName("Bob").lastName("Corp")
                .email("bob@corp.com").dateOfBirth(LocalDate.of(1970, 6, 15))
                .accountType("Corporate").build();
    }

    @Test
    void createAccountHolder_success() {
        when(accountHolderRepository.existsByEmail(any())).thenReturn(false);
        when(accountHolderRepository.save(any())).thenReturn(individual);

        AccountHolderDTO dto = AccountHolderDTO.builder()
                .firstName("Alice").lastName("Jones").email("alice@test.com")
                .dateOfBirth(LocalDate.of(1985, 1, 1)).accountType("Individual").build();

        AccountHolderDTO result = accountHolderService.createAccountHolder(dto);
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
    }

    @Test
    void createAccountHolder_duplicateEmail_throws() {
        when(accountHolderRepository.existsByEmail("alice@test.com")).thenReturn(true);
        AccountHolderDTO dto = AccountHolderDTO.builder()
                .firstName("Alice").lastName("Jones").email("alice@test.com")
                .dateOfBirth(LocalDate.of(1985, 1, 1)).build();

        assertThatThrownBy(() -> accountHolderService.createAccountHolder(dto))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getAccountHoldersByAge_filtersCorrectly() {
        when(accountHolderRepository.findAll()).thenReturn(Arrays.asList(individual, corporate));
        // Both born well before 1990, so both are >18
        List<AccountHolderDTO> result = accountHolderService.getAccountHoldersByAge(18);
        assertThat(result).hasSize(2);
    }

    @Test
    void getCustomerSegmentation_groupsByAccountType() {
        when(accountHolderRepository.findAll()).thenReturn(Arrays.asList(individual, corporate));
        Map<String, List<AccountHolderDTO>> result = accountHolderService.getCustomerSegmentation();
        assertThat(result).containsKeys("Individual", "Corporate");
    }
}
