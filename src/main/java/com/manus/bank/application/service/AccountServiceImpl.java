package com.manus.bank.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.manus.bank.application.dto.AccountResponseDto;
import com.manus.bank.application.dto.CreateAccountDto;
import com.manus.bank.domain.entity.Account;
import com.manus.bank.domain.service.AccountService;
import com.manus.bank.infrastructure.repository.AccountRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;

    @Override
    public AccountResponseDto createAccount(CreateAccountDto dto) {
        log.info("Criando nova conta para CPF: {}", dto.getCpf());

        if (accountRepository.findByCpf(dto.getCpf()).isPresent()) {
            log.warn("Tentativa de criar conta com CPF já existente: {}", dto.getCpf());
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        if (accountRepository.findByEmail(dto.getEmail()).isPresent()) {
            log.warn("Tentativa de criar conta com email já existente: {}", dto.getEmail());
            throw new IllegalArgumentException("Email já cadastrado");
        }
        System.out.println(dto.getState());
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .cpf(dto.getCpf())
                .holderName(dto.getHolderName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .zipCode(dto.getZipCode())
                .balance(dto.getBalance())
                .status(Account.AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Conta criada com sucesso. Número da conta: {}", savedAccount.getAccountNumber());

        return mapToResponseDto(savedAccount);
    }

    @Override
    public Optional<AccountResponseDto> getAccountById(String id) {
        log.info("Buscando conta por ID: {}", id);
        return accountRepository.findById(id).map(this::mapToResponseDto);
    }

    @Override
    public Optional<AccountResponseDto> getAccountByCpf(String cpf) {
        log.info("Buscando conta por CPF: {}", cpf);
        return accountRepository.findByCpf(cpf).map(this::mapToResponseDto);
    }

    @Override
    public List<AccountResponseDto> getAllAccounts() {
        log.info("Buscando todas as contas");
        return accountRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccountResponseDto updateAccount(String id, CreateAccountDto dto) {
        log.info("Atualizando conta: {}", id);

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        account.setHolderName(dto.getHolderName());
        account.setEmail(dto.getEmail());
        account.setPhone(dto.getPhone());
        account.setAddress(dto.getAddress());
        account.setCity(dto.getCity());
        account.setState(dto.getState());
        account.setZipCode(dto.getZipCode());
        account.setStatus(
                Account.AccountStatus.valueOf(dto.getStatus().name()));
        account.setUpdatedAt(LocalDateTime.now());

        Account updatedAccount = accountRepository.save(account);
        log.info("Conta atualizada com sucesso: {}", id);

        return mapToResponseDto(updatedAccount);
    }

    @Override
    public void deleteAccount(String id) {
        log.info("Deletando conta: {}", id);

        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("Account not found");
        }

        accountRepository.deleteById(id);

        log.info("Conta deletada: {}", id);
    }

    private String generateAccountNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private AccountResponseDto mapToResponseDto(Account account) {
        return AccountResponseDto.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .cpf(account.getCpf())
                .holderName(account.getHolderName())
                .email(account.getEmail())
                .phone(account.getPhone())
                .address(account.getAddress())
                .city(account.getCity())
                .state(account.getState())
                .zipCode(account.getZipCode())
                .balance(account.getBalance())
                .status(account.getStatus().toString())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
