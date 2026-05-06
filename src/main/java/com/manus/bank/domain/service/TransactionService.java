package com.manus.bank.domain.service;

import com.manus.bank.application.dto.TransactionDto;
import com.manus.bank.domain.entity.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionService {
    Transaction executeTransaction(TransactionDto dto);
    Optional<Transaction> getTransactionById(String id);
    List<Transaction> getAccountTransactions(String accountId);
    List<Transaction> getAllTransactions();
}
