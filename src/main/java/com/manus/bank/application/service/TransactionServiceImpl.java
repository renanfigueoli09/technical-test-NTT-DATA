package com.manus.bank.application.service;

import com.manus.bank.application.dto.TransactionDto;
import com.manus.bank.domain.entity.Account;
import com.manus.bank.domain.entity.Transaction;
import com.manus.bank.domain.service.TransactionService;
import com.manus.bank.infrastructure.event.TransactionEventPublisher;
import com.manus.bank.infrastructure.repository.AccountRepository;
import com.manus.bank.infrastructure.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionEventPublisher eventPublisher;

    @Override
    @Transactional
    public Transaction executeTransaction(TransactionDto dto) {
        log.info("Iniciando transação: tipo={}, valor={}, conta_origem={}",
                dto.getType(), dto.getAmount(), dto.getSourceAccountId());

        try {
            Transaction.TransactionType type = Transaction.TransactionType.valueOf(dto.getType());

            validateTransaction(dto, type);

            Transaction transaction = Transaction.builder()
                    .sourceAccountId(dto.getSourceAccountId())
                    .targetAccountId(dto.getTargetAccountId())
                    .amount(dto.getAmount())
                    .type(type)
                    .status(Transaction.TransactionStatus.PENDING)
                    .description(dto.getDescription())
                    .createdAt(LocalDateTime.now())
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);
            log.info("Transação criada com status PENDING: {}", savedTransaction.getId());

            eventPublisher.publishTransactionEvent(savedTransaction);
            log.info("Transação publicada no Kafka para processamento: {}", savedTransaction.getId());

            return savedTransaction;

        } catch (IllegalArgumentException e) {
            log.warn("Erro de validação na transação: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro ao executar transação", e);
            throw new RuntimeException("Erro ao executar transação: " + e.getMessage(), e);
        }
    }

    private void validateTransaction(TransactionDto dto, Transaction.TransactionType type) {
        Account sourceAccount = accountRepository.findById(dto.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de origem não encontrada"));

        if (type == Transaction.TransactionType.WITHDRAWAL || type == Transaction.TransactionType.TRANSFER) {
            if (sourceAccount.getBalance().compareTo(dto.getAmount()) < 0) {
                throw new IllegalArgumentException(
                        String.format("Saldo insuficiente. Saldo: %.2f, Solicitado: %.2f",
                                sourceAccount.getBalance(), dto.getAmount()));
            }
        }

        if (type == Transaction.TransactionType.TRANSFER) {
            if (dto.getTargetAccountId() == null || dto.getTargetAccountId().isBlank()) {
                throw new IllegalArgumentException("ID da conta de destino é obrigatório para transferências");
            }
            accountRepository.findById(dto.getTargetAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Conta de destino não encontrada"));
        }
    }

    @Override
    public Optional<Transaction> getTransactionById(String id) {
        log.info("Buscando transação por ID: {}", id);
        return transactionRepository.findById(id);
    }

    @Override
    public List<Transaction> getAccountTransactions(String accountId) {
        log.info("Buscando transações da conta: {}", accountId);
        return transactionRepository.findBySourceAccountIdOrTargetAccountId(accountId, accountId);
    }

    @Override
    public List<Transaction> getAllTransactions() {
        log.info("Buscando todas as transações");
        return transactionRepository.findAll();
    }
}
