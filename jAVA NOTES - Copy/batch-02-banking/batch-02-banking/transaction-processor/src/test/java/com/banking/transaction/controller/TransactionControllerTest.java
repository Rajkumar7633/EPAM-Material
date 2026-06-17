package com.banking.transaction.controller;

import com.banking.transaction.dto.TransactionDTO;
import com.banking.transaction.entity.TransactionStatus;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  TransactionService transactionService;

    @Test
    void getAllTransactions_returns200() throws Exception {
        TransactionDTO dto = TransactionDTO.builder()
                .id(1L).transactionRef("TXN-001").sourceAccountId(1L)
                .type(TransactionType.DEPOSIT).amount(new BigDecimal("1000"))
                .status(TransactionStatus.COMPLETED).build();

        when(transactionService.getAllTransactions()).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionRef").value("TXN-001"));
    }

    @Test
    void getById_returns200() throws Exception {
        TransactionDTO dto = TransactionDTO.builder()
                .id(1L).sourceAccountId(1L).type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500")).build();

        when(transactionService.getById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createTransaction_returns201() throws Exception {
        TransactionDTO input = TransactionDTO.builder()
                .sourceAccountId(1L).type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500")).build();
        TransactionDTO saved = TransactionDTO.builder()
                .id(1L).sourceAccountId(1L).type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500")).status(TransactionStatus.COMPLETED)
                .timestamp(LocalDateTime.now()).build();

        when(transactionService.createTransaction(any())).thenReturn(saved);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getStats_returns200() throws Exception {
        when(transactionService.getAccountStats(1L)).thenReturn(
                com.banking.transaction.dto.TransactionStatsDTO.builder()
                        .accountId(1L).totalCount(5).totalAmount(new BigDecimal("2500")).build());

        mockMvc.perform(get("/api/transactions/account/1/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(5));
    }

    @Test
    void getMonthlyTrend_returns200() throws Exception {
        Map<String, BigDecimal> trend = new HashMap<>();
        trend.put("2025-01", new BigDecimal("1500.00"));

        when(transactionService.getMonthlyTrend(1L)).thenReturn(trend);

        mockMvc.perform(get("/api/transactions/account/1/monthly-trend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['2025-01']").value(1500.00));
    }
}
