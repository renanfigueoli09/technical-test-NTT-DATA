package com.manus.bank.infrastructure.repository;

import com.manus.bank.domain.entity.CepLookup;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CepLookupRepository extends MongoRepository<CepLookup, String> {
    Optional<CepLookup> findByCep(String cep);
}
