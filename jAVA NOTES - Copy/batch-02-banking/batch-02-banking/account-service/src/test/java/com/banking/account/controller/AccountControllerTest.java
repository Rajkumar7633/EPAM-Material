package com.banking.account.controller;

import com.banking.account.dto.AccountDTO;
import com.banking.account.entity.AccountStatus;
import com.banking.account.entity.AccountType;
import com.banking.account.service.AccountOperationService;
import com.banking.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  AccountService accountService;
    @MockBean  AccountOperationService accountOperationService;

    @Test
    void getAllAccounts_returns200() throws Exception {
        AccountDTO dto = AccountDTO.builder()
                .id(1L).accountNumber("ACC001").balance(new BigDecimal("1000"))
                .accountType(AccountType.SAVINGS).status(AccountStatus.ACTIVE).build();
        when(accountService.getAllAccounts()).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getAccountById_returns200() throws Exception {
        AccountDTO dto = AccountDTO.builder().id(1L).balance(new BigDecimal("500")).build();
        when(accountService.getAccountById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createAccount_returns201() throws Exception {
        AccountDTO dto = AccountDTO.builder()
                .accountType(AccountType.SAVINGS).balance(new BigDecimal("500")).build();
        AccountDTO saved = AccountDTO.builder().id(1L).accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("500")).status(AccountStatus.ACTIVE).build();

        when(accountService.createAccount(eq(1L), any())).thenReturn(saved);

        mockMvc.perform(post("/api/accounts/holder/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getByStatus_returns200() throws Exception {
        when(accountService.getAccountsByStatus(AccountStatus.ACTIVE))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/accounts/status/ACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    void getSortedByBalance_returns200() throws Exception {
        when(accountService.getAccountsSortedByBalance()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/accounts/sorted-by-balance"))
                .andExpect(status().isOk());
    }
}
