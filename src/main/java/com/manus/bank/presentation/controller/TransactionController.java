package com.manus.bank.presentation.controller;

import com.manus.bank.application.dto.TransactionDto;
import com.manus.bank.domain.entity.Transaction;
import com.manus.bank.domain.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Operações de transações bancárias")
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Executar transação", description = "Executa uma transação bancária (depósito, saque ou transferência)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transação executada com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Transaction.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "422", description = "Saldo insuficiente ou conta não encontrada")
    })
    public ResponseEntity<Transaction> executeTransaction(@Valid @RequestBody TransactionDto dto) {
        Transaction transaction = transactionService.executeTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar transação por ID", description = "Retorna os dados de uma transação específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transação encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Transaction.class))),
            @ApiResponse(responseCode = "404", description = "Transação não encontrada")
    })
    public ResponseEntity<Transaction> getTransactionById(@PathVariable String id) {
        return transactionService.getTransactionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Listar transações de uma conta", description = "Retorna todas as transações de uma conta específica")
    @ApiResponse(responseCode = "200", description = "Lista de transações",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Transaction.class)))
    public ResponseEntity<List<Transaction>> getAccountTransactions(@PathVariable String accountId) {
        List<Transaction> transactions = transactionService.getAccountTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping
    @Operation(summary = "Listar todas as transações", description = "Retorna uma lista de todas as transações")
    @ApiResponse(responseCode = "200", description = "Lista de transações",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Transaction.class)))
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }
}
