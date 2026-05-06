package com.manus.bank.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manus.bank.domain.entity.Account;
import com.manus.bank.domain.entity.Transaction;
import com.manus.bank.infrastructure.repository.AccountRepository;
import com.manus.bank.infrastructure.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "bank-transactions", groupId = "bank-transactions-group")
    public void processTransaction(String message) {
        try {
            log.info("Recebido evento de transação do Kafka: {}", message);

            Transaction transaction = objectMapper.readValue(message, Transaction.class);

            switch (transaction.getType()) {
                case DEPOSIT:
                    processDeposit(transaction);
                    break;
                case WITHDRAWAL:
                    processWithdrawal(transaction);
                    break;
                case TRANSFER:
                    processTransfer(transaction);
                    break;
            }

            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transaction.setProcessedAt(LocalDateTime.now());
            transactionRepository.save(transaction);

            log.info("Transação processada com sucesso: {}", transaction.getId());

        } catch (IllegalArgumentException e) {
            log.warn("Erro de validação ao processar transação: {}", e.getMessage());
            handleTransactionError(message, Transaction.TransactionStatus.FAILED, e.getMessage());
        } catch (Exception e) {
            log.error("Erro ao processar transação do Kafka", e);
            handleTransactionError(message, Transaction.TransactionStatus.FAILED, e.getMessage());
        }
    }

    private void processDeposit(Transaction transaction) {
        Account account = accountRepository.findById(transaction.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de depósito não encontrada"));

        account.setBalance(account.getBalance().add(transaction.getAmount()));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);

        log.info("Depósito processado. Conta: {}, Valor: {}, Novo saldo: {}",
                account.getAccountNumber(), transaction.getAmount(), account.getBalance());
    }

    private void processWithdrawal(Transaction transaction) {
        Account account = accountRepository.findById(transaction.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de saque não encontrada"));

        if (account.getBalance().compareTo(transaction.getAmount()) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para saque");
        }

        account.setBalance(account.getBalance().subtract(transaction.getAmount()));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);

        log.info("Saque processado. Conta: {}, Valor: {}, Novo saldo: {}",
                account.getAccountNumber(), transaction.getAmount(), account.getBalance());
    }

    private void processTransfer(Transaction transaction) {
        Account sourceAccount = accountRepository.findById(transaction.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de origem não encontrada"));

        Account targetAccount = accountRepository.findById(transaction.getTargetAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de destino não encontrada"));

        if (sourceAccount.getBalance().compareTo(transaction.getAmount()) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para transferência");
        }

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(transaction.getAmount()));
        targetAccount.setBalance(targetAccount.getBalance().add(transaction.getAmount()));

        sourceAccount.setUpdatedAt(LocalDateTime.now());
        targetAccount.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        log.info("Transferência processada. De: {} Para: {} Valor: {}",
                sourceAccount.getAccountNumber(), targetAccount.getAccountNumber(), transaction.getAmount());
    }

    private void handleTransactionError(String message, Transaction.TransactionStatus status, String errorMessage) {
        try {
            Transaction transaction = objectMapper.readValue(message, Transaction.class);
            transaction.setStatus(status);
            transaction.setProcessedAt(LocalDateTime.now());
            transactionRepository.save(transaction);
            log.error("Transação marcada como falha: {} - Motivo: {}", transaction.getId(), errorMessage);
        } catch (Exception e) {
            log.error("Erro ao marcar transação como falha", e);
        }
    }
}
