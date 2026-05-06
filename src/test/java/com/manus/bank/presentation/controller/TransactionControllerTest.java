package com.manus.bank.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manus.bank.application.dto.TransactionDto;
import com.manus.bank.domain.entity.Transaction;
import com.manus.bank.domain.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@DisplayName("TransactionController Tests")
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private com.manus.bank.infrastructure.repository.AccountRepository accountRepository;

    @MockBean
    private com.manus.bank.infrastructure.repository.TransactionRepository transactionRepository;

    @MockBean
    private com.manus.bank.infrastructure.repository.CepLookupRepository cepLookupRepository;

    private TransactionDto transactionDto;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        transactionDto = TransactionDto.builder()
                .sourceAccountId("507f1f77bcf86cd799439011")
                .targetAccountId("507f1f77bcf86cd799439012")
                .amount(new BigDecimal("100.00"))
                .type("TRANSFER")
                .description("Transferência de teste")
                .build();

        transaction = Transaction.builder()
                .id("507f1f77bcf86cd799439013")
                .sourceAccountId("507f1f77bcf86cd799439011")
                .targetAccountId("507f1f77bcf86cd799439012")
                .amount(new BigDecimal("100.00"))
                .type(Transaction.TransactionType.TRANSFER)
                .status(Transaction.TransactionStatus.COMPLETED)
                .description("Transferência de teste")
                .createdAt(LocalDateTime.now())
                .processedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should execute transaction successfully")
    void testExecuteTransactionSuccess() throws Exception {
        when(transactionService.executeTransaction(any(TransactionDto.class))).thenReturn(transaction);

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(transaction.getId()))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.amount").value(100.00));
    }

    @Test
    @DisplayName("Should get transaction by ID successfully")
    void testGetTransactionByIdSuccess() throws Exception {
        when(transactionService.getTransactionById("507f1f77bcf86cd799439013")).thenReturn(Optional.of(transaction));

        mockMvc.perform(get("/api/v1/transactions/507f1f77bcf86cd799439013")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(transaction.getId()))
                .andExpect(jsonPath("$.type").value("TRANSFER"));
    }

    @Test
    @DisplayName("Should return 404 when transaction not found")
    void testGetTransactionByIdNotFound() throws Exception {
        when(transactionService.getTransactionById("nonexistent")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/transactions/nonexistent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get account transactions successfully")
    void testGetAccountTransactionsSuccess() throws Exception {
        List<Transaction> transactions = List.of(transaction);
        when(transactionService.getAccountTransactions("507f1f77bcf86cd799439011")).thenReturn(transactions);

        mockMvc.perform(get("/api/v1/transactions/account/507f1f77bcf86cd799439011")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(transaction.getId()));
    }

    @Test
    @DisplayName("Should get all transactions successfully")
    void testGetAllTransactionsSuccess() throws Exception {
        List<Transaction> transactions = List.of(transaction);
        when(transactionService.getAllTransactions()).thenReturn(transactions);

        mockMvc.perform(get("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(transaction.getId()));
    }

    @Test
    @DisplayName("Should return 400 for invalid transaction data")
    void testExecuteTransactionWithInvalidData() throws Exception {
        TransactionDto invalidDto = TransactionDto.builder()
                .sourceAccountId("")
                .amount(new BigDecimal("-100.00"))
                .type("")
                .build();

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }
}
