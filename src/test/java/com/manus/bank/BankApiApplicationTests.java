package com.manus.bank;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.junit.jupiter.api.Disabled;

@Disabled
@SpringBootTest(properties = {
    "spring.data.mongodb.uri=mongodb://localhost:27017/test",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration,org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration"
})
class BankApiApplicationTests {

    @MockBean
    private com.manus.bank.infrastructure.repository.AccountRepository accountRepository;

    @MockBean
    private com.manus.bank.infrastructure.repository.TransactionRepository transactionRepository;

    @MockBean
    private com.manus.bank.infrastructure.repository.CepLookupRepository cepLookupRepository;

	@Test
	void contextLoads() {
	}

}
