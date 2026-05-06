package com.manus.bank.infrastructure.repository;

import com.manus.bank.domain.entity.Account;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends MongoRepository<Account, String> {
    Optional<Account> findByCpf(String cpf);
    Optional<Account> findByAccountNumber(String accountNumber);
    Optional<Account> findByEmail(String email);
}
