package com.manus.bank.infrastructure.repository;

import com.manus.bank.domain.entity.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findBySourceAccountId(String sourceAccountId);
    List<Transaction> findByTargetAccountId(String targetAccountId);
    List<Transaction> findBySourceAccountIdOrTargetAccountId(String sourceAccountId, String targetAccountId);
}
