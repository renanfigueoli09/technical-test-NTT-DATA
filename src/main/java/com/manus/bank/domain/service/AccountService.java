package com.manus.bank.domain.service;

import com.manus.bank.application.dto.AccountResponseDto;
import com.manus.bank.application.dto.CreateAccountDto;
import com.manus.bank.domain.entity.Account;

import java.util.List;
import java.util.Optional;

public interface AccountService {
    AccountResponseDto createAccount(CreateAccountDto dto);
    Optional<AccountResponseDto> getAccountById(String id);
    Optional<AccountResponseDto> getAccountByCpf(String cpf);
    List<AccountResponseDto> getAllAccounts();
    AccountResponseDto updateAccount(String id, CreateAccountDto dto);
    void deleteAccount(String id);
}
