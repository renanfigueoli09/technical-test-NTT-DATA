package com.manus.bank.application.service;

import com.manus.bank.application.dto.TransactionDto;
import com.manus.bank.domain.entity.Account;
import com.manus.bank.domain.entity.Transaction;
import com.manus.bank.infrastructure.event.TransactionEventPublisher;
import com.manus.bank.infrastructure.repository.AccountRepository;
import com.manus.bank.infrastructure.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionServiceImpl Tests")
class TransactionServiceImplTest {

        @Mock
        private TransactionRepository transactionRepository;

        @Mock
        private AccountRepository accountRepository;

        @Mock
        private TransactionEventPublisher eventPublisher;

        @InjectMocks
        private TransactionServiceImpl transactionService;

        private Account sourceAccount;
        private Account targetAccount;
        private TransactionDto transactionDto;
        private Transaction transaction;

        @BeforeEach
        void setUp() {
                sourceAccount = Account.builder()
                                .id("507f1f77bcf86cd799439011")
                                .accountNumber("1234567890")
                                .cpf("12345678901")
                                .holderName("João Silva")
                                .email("joao@example.com")
                                .balance(new BigDecimal("1000.00"))
                                .status(Account.AccountStatus.ACTIVE)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                targetAccount = Account.builder()
                                .id("507f1f77bcf86cd799439012")
                                .accountNumber("0987654321")
                                .cpf("10987654321")
                                .holderName("Maria Santos")
                                .email("maria@example.com")
                                .balance(new BigDecimal("500.00"))
                                .status(Account.AccountStatus.ACTIVE)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                transactionDto = TransactionDto.builder()
                                .sourceAccountId(sourceAccount.getId())
                                .targetAccountId(targetAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type("TRANSFER")
                                .description("Transferência de teste")
                                .build();

                // Com novo fluxo, a transação é criada com status PENDING
                transaction = Transaction.builder()
                                .id("507f1f77bcf86cd799439013")
                                .sourceAccountId(sourceAccount.getId())
                                .targetAccountId(targetAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type(Transaction.TransactionType.TRANSFER)
                                .status(Transaction.TransactionStatus.PENDING)
                                .description("Transferência de teste")
                                .createdAt(LocalDateTime.now())
                                .build();
        }

        @Test
        @DisplayName("Should create transfer transaction with PENDING status and publish to Kafka")
        void testExecuteTransferSuccess() {
                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
                when(accountRepository.findById(targetAccount.getId())).thenReturn(Optional.of(targetAccount));
                when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

                Transaction result = transactionService.executeTransaction(transactionDto);

                assertNotNull(result);
                // Com novo fluxo assíncrono, transação é criada com status PENDING
                assertEquals(Transaction.TransactionStatus.PENDING, result.getStatus());
                assertNotNull(result.getCreatedAt());

                // Valida que as contas foram consultadas
                verify(accountRepository, times(2)).findById(any());
                // Valida que a transação foi salva
                verify(transactionRepository, times(1)).save(any(Transaction.class));
                // Valida que foi publicada no Kafka
                verify(eventPublisher, times(1)).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when source account not found")
        void testExecuteTransactionSourceAccountNotFound() {
                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> transactionService.executeTransaction(transactionDto));

                assertTrue(exception.getMessage().contains("Conta de origem não encontrada"));

                // Não deve salvar a transação se validação falhar
                verify(transactionRepository, never()).save(any(Transaction.class));
                verify(eventPublisher, never()).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when target account not found")
        void testExecuteTransactionTargetAccountNotFound() {
                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
                when(accountRepository.findById(targetAccount.getId())).thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> transactionService.executeTransaction(transactionDto));

                assertTrue(exception.getMessage().contains("Conta de destino não encontrada"));

                verify(transactionRepository, never()).save(any(Transaction.class));
                verify(eventPublisher, never()).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when insufficient balance for transfer")
        void testExecuteTransactionInsufficientBalance() {
                sourceAccount.setBalance(new BigDecimal("50.00"));
                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> transactionService.executeTransaction(transactionDto));

                assertTrue(exception.getMessage().contains("Saldo insuficiente"));

                verify(transactionRepository, never()).save(any(Transaction.class));
                verify(eventPublisher, never()).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should create deposit transaction with PENDING status and publish to Kafka")
        void testExecuteDepositSuccess() {
                TransactionDto depositDto = TransactionDto.builder()
                                .sourceAccountId(sourceAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type("DEPOSIT")
                                .description("Depósito de teste")
                                .build();

                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
                when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

                Transaction result = transactionService.executeTransaction(depositDto);

                assertNotNull(result);
                assertEquals(Transaction.TransactionStatus.PENDING, result.getStatus());

                verify(accountRepository, times(1)).findById(sourceAccount.getId());
                verify(transactionRepository, times(1)).save(any(Transaction.class));
                verify(eventPublisher, times(1)).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should create withdrawal transaction with PENDING status and publish to Kafka")
        void testExecuteWithdrawalSuccess() {
                TransactionDto withdrawalDto = TransactionDto.builder()
                                .sourceAccountId(sourceAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type("WITHDRAWAL")
                                .description("Saque de teste")
                                .build();

                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
                when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

                Transaction result = transactionService.executeTransaction(withdrawalDto);

                assertNotNull(result);
                assertEquals(Transaction.TransactionStatus.PENDING, result.getStatus());

                verify(accountRepository, times(1)).findById(sourceAccount.getId());
                verify(transactionRepository, times(1)).save(any(Transaction.class));
                verify(eventPublisher, times(1)).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when withdrawal has insufficient balance")
        void testExecuteWithdrawalInsufficientBalance() {
                sourceAccount.setBalance(new BigDecimal("50.00"));
                TransactionDto withdrawalDto = TransactionDto.builder()
                                .sourceAccountId(sourceAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type("WITHDRAWAL")
                                .description("Saque de teste")
                                .build();

                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> transactionService.executeTransaction(withdrawalDto));

                assertTrue(exception.getMessage().contains("Saldo insuficiente"));

                verify(transactionRepository, never()).save(any(Transaction.class));
                verify(eventPublisher, never()).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when target account ID is missing for transfer")
        void testExecuteTransferWithoutTargetAccount() {
                TransactionDto transferWithoutTarget = TransactionDto.builder()
                                .sourceAccountId(sourceAccount.getId())
                                .amount(new BigDecimal("100.00"))
                                .type("TRANSFER")
                                .description("Transferência sem destino")
                                .build();

                when(accountRepository.findById(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> transactionService.executeTransaction(transferWithoutTarget));

                assertTrue(exception.getMessage().contains("ID da conta de destino"));

                verify(transactionRepository, never()).save(any(Transaction.class));
                verify(eventPublisher, never()).publishTransactionEvent(any(Transaction.class));
        }

        @Test
        @DisplayName("Should get transaction by ID successfully")
        void testGetTransactionByIdSuccess() {
                when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

                Optional<Transaction> result = transactionService.getTransactionById(transaction.getId());

                assertTrue(result.isPresent());
                assertEquals(transaction.getId(), result.get().getId());

                verify(transactionRepository, times(1)).findById(transaction.getId());
        }

        @Test
        @DisplayName("Should get account transactions successfully")
        void testGetAccountTransactionsSuccess() {
                List<Transaction> transactions = List.of(transaction);
                when(transactionRepository.findBySourceAccountIdOrTargetAccountId(sourceAccount.getId(),
                                sourceAccount.getId()))
                                .thenReturn(transactions);

                List<Transaction> result = transactionService.getAccountTransactions(sourceAccount.getId());

                assertNotNull(result);
                assertEquals(1, result.size());

                verify(transactionRepository, times(1)).findBySourceAccountIdOrTargetAccountId(sourceAccount.getId(),
                                sourceAccount.getId());
        }

        @Test
        @DisplayName("Should get all transactions successfully")
        void testGetAllTransactionsSuccess() {
                List<Transaction> transactions = List.of(transaction);
                when(transactionRepository.findAll()).thenReturn(transactions);

                List<Transaction> result = transactionService.getAllTransactions();

                assertNotNull(result);
                assertEquals(1, result.size());

                verify(transactionRepository, times(1)).findAll();
        }
}
