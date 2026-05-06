package com.manus.bank.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.manus.bank.application.dto.AccountResponseDto;
import com.manus.bank.application.dto.CreateAccountDto;
import com.manus.bank.domain.entity.Account;
import com.manus.bank.infrastructure.enums.AccountStatus;
import com.manus.bank.infrastructure.repository.AccountRepository;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void shouldCreateAccountSuccessfully() {
        CreateAccountDto dto = buildCreateDto();

        when(accountRepository.findByCpf(dto.getCpf())).thenReturn(Optional.empty());
        when(accountRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDto response = accountService.createAccount(dto);

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(accountCaptor.capture());

        Account savedAccount = accountCaptor.getValue();

        assertNotNull(response);
        assertEquals(dto.getCpf(), response.getCpf());
        assertEquals(dto.getHolderName(), response.getHolderName());
        assertEquals(dto.getEmail(), response.getEmail());
        assertEquals(dto.getPhone(), response.getPhone());
        assertEquals(dto.getAddress(), response.getAddress());
        assertEquals(dto.getCity(), response.getCity());
        assertEquals(dto.getState(), response.getState());
        assertEquals(dto.getZipCode(), response.getZipCode());
        assertEquals(dto.getBalance(), response.getBalance());
        assertEquals(Account.AccountStatus.ACTIVE.toString(), response.getStatus());

        assertNotNull(savedAccount.getAccountNumber());
        assertEquals(10, savedAccount.getAccountNumber().length());
        assertEquals(dto.getCpf(), savedAccount.getCpf());
        assertEquals(dto.getHolderName(), savedAccount.getHolderName());
        assertEquals(dto.getEmail(), savedAccount.getEmail());
        assertEquals(dto.getPhone(), savedAccount.getPhone());
        assertEquals(dto.getAddress(), savedAccount.getAddress());
        assertEquals(dto.getCity(), savedAccount.getCity());
        assertEquals(dto.getState(), savedAccount.getState());
        assertEquals(dto.getZipCode(), savedAccount.getZipCode());
        assertEquals(dto.getBalance(), savedAccount.getBalance());
        assertEquals(Account.AccountStatus.ACTIVE, savedAccount.getStatus());
        assertNotNull(savedAccount.getCreatedAt());
        assertNotNull(savedAccount.getUpdatedAt());
    }

    @Test
    void shouldThrowExceptionWhenCpfAlreadyExists() {
        CreateAccountDto dto = buildCreateDto();

        when(accountRepository.findByCpf(dto.getCpf())).thenReturn(Optional.of(buildAccount()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(dto));

        assertEquals("CPF já cadastrado", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        CreateAccountDto dto = buildCreateDto();

        when(accountRepository.findByCpf(dto.getCpf())).thenReturn(Optional.empty());
        when(accountRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(buildAccount()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.createAccount(dto));

        assertEquals("Email já cadastrado", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldReturnAccountByIdWhenFound() {
        Account account = buildAccount();

        when(accountRepository.findById(account.getId())).thenReturn(Optional.of(account));

        Optional<AccountResponseDto> result = accountService.getAccountById(account.getId());

        assertTrue(result.isPresent());
        assertEquals(account.getId(), result.get().getId());
        assertEquals(account.getCpf(), result.get().getCpf());
        assertEquals(account.getHolderName(), result.get().getHolderName());
        assertEquals(account.getEmail(), result.get().getEmail());
        assertEquals(account.getPhone(), result.get().getPhone());
        assertEquals(account.getAddress(), result.get().getAddress());
        assertEquals(account.getCity(), result.get().getCity());
        assertEquals(account.getState(), result.get().getState());
        assertEquals(account.getZipCode(), result.get().getZipCode());
        assertEquals(account.getBalance(), result.get().getBalance());
        assertEquals(account.getStatus().toString(), result.get().getStatus());
    }

    @Test
    void shouldReturnEmptyWhenAccountByIdNotFound() {
        when(accountRepository.findById("not-found")).thenReturn(Optional.empty());

        Optional<AccountResponseDto> result = accountService.getAccountById("not-found");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAccountByCpfWhenFound() {
        Account account = buildAccount();

        when(accountRepository.findByCpf(account.getCpf())).thenReturn(Optional.of(account));

        Optional<AccountResponseDto> result = accountService.getAccountByCpf(account.getCpf());

        assertTrue(result.isPresent());
        assertEquals(account.getId(), result.get().getId());
        assertEquals(account.getCpf(), result.get().getCpf());
        assertEquals(account.getHolderName(), result.get().getHolderName());
        assertEquals(account.getEmail(), result.get().getEmail());
        assertEquals(account.getPhone(), result.get().getPhone());
        assertEquals(account.getAddress(), result.get().getAddress());
        assertEquals(account.getCity(), result.get().getCity());
        assertEquals(account.getState(), result.get().getState());
        assertEquals(account.getZipCode(), result.get().getZipCode());
        assertEquals(account.getBalance(), result.get().getBalance());
        assertEquals(account.getStatus().toString(), result.get().getStatus());
    }

    @Test
    void shouldReturnEmptyWhenAccountByCpfNotFound() {
        when(accountRepository.findByCpf("00000000000")).thenReturn(Optional.empty());

        Optional<AccountResponseDto> result = accountService.getAccountByCpf("00000000000");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllAccounts() {
        Account account1 = buildAccount();
        Account account2 = buildAccount();
        account2.setId("acc-2");
        account2.setCpf("22222222222");
        account2.setEmail("second@example.com");

        when(accountRepository.findAll()).thenReturn(List.of(account1, account2));

        List<AccountResponseDto> result = accountService.getAllAccounts();

        assertEquals(2, result.size());
        assertEquals(account1.getId(), result.get(0).getId());
        assertEquals(account2.getId(), result.get(1).getId());
        assertEquals(account1.getCpf(), result.get(0).getCpf());
        assertEquals(account2.getCpf(), result.get(1).getCpf());
    }

    @Test
    void shouldUpdateAccountSuccessfully() {
        String id = "acc-1";
        CreateAccountDto dto = buildCreateDto();
        dto.setHolderName("Updated Holder");
        dto.setEmail("updated@example.com");
        dto.setPhone("11999999999");
        dto.setAddress("New Address");
        dto.setCity("Rio de Janeiro");
        dto.setState("RJ");
        dto.setZipCode("20000-000");
        dto.setStatus(AccountStatus.INACTIVE);

        Account existingAccount = buildAccount();
        existingAccount.setId(id);
        existingAccount.setStatus(Account.AccountStatus.ACTIVE);

        when(accountRepository.findById(id)).thenReturn(Optional.of(existingAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponseDto result = accountService.updateAccount(id, dto);

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(accountCaptor.capture());

        Account updatedAccount = accountCaptor.getValue();

        assertEquals(id, result.getId());
        assertEquals(dto.getHolderName(), result.getHolderName());
        assertEquals(dto.getEmail(), result.getEmail());
        assertEquals(dto.getPhone(), result.getPhone());
        assertEquals(dto.getAddress(), result.getAddress());
        assertEquals(dto.getCity(), result.getCity());
        assertEquals(dto.getState(), result.getState());
        assertEquals(dto.getZipCode(), result.getZipCode());
        assertEquals(Account.AccountStatus.INACTIVE.toString(), result.getStatus());

        assertEquals(dto.getHolderName(), updatedAccount.getHolderName());
        assertEquals(dto.getEmail(), updatedAccount.getEmail());
        assertEquals(dto.getPhone(), updatedAccount.getPhone());
        assertEquals(dto.getAddress(), updatedAccount.getAddress());
        assertEquals(dto.getCity(), updatedAccount.getCity());
        assertEquals(dto.getState(), updatedAccount.getState());
        assertEquals(dto.getZipCode(), updatedAccount.getZipCode());
        assertEquals(Account.AccountStatus.INACTIVE, updatedAccount.getStatus());
        assertNotNull(updatedAccount.getUpdatedAt());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingMissingAccount() {
        when(accountRepository.findById("missing-id")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.updateAccount("missing-id", buildCreateDto()));

        assertEquals("Conta não encontrada", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldDeleteAccountSuccessfully() {
        String id = "acc-1";

        when(accountRepository.existsById(id)).thenReturn(true);

        accountService.deleteAccount(id);

        verify(accountRepository).deleteById(id);
    }

    @Test
    void shouldThrowExceptionWhenDeletingMissingAccount() {
        String id = "missing-id";

        when(accountRepository.existsById(id)).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> accountService.deleteAccount(id));

        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository, never()).deleteById(eq(id));
    }

    private CreateAccountDto buildCreateDto() {
        return CreateAccountDto.builder()
                .cpf("12345678901")
                .holderName("John Doe")
                .email("john.doe@example.com")
                .phone("11999999999")
                .address("Street 123")
                .city("São Paulo")
                .state("SP")
                .zipCode("01010-100")
                .balance(new BigDecimal("1500.50"))
                .status(AccountStatus.ACTIVE)
                .build();
    }

    private Account buildAccount() {
        return Account.builder()
                .id("acc-1")
                .accountNumber("1234567890")
                .cpf("12345678901")
                .holderName("John Doe")
                .email("john.doe@example.com")
                .phone("11999999999")
                .address("Street 123")
                .city("São Paulo")
                .state("SP")
                .zipCode("01010-100")
                .balance(new BigDecimal("1500.50"))
                .status(Account.AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now())
                .build();
    }
}