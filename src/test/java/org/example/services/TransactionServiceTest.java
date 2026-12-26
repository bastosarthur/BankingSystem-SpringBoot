package org.example.services;

import org.example.dto.requests.DepositRequest;
import org.example.dto.requests.WithdrawRequest;
import org.example.dto.responses.TransactionResponse;
import org.example.entities.Account;
import org.example.entities.AuditLogs;
import org.example.entities.FinancialLedger;
import org.example.entities.Transaction;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.exceptions.InsufficientBalanceException;
import org.example.exceptions.InvalidAccountStatusException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.repositories.*;
import org.example.testdata.AccountTestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRep;

    @Mock
    private AccountCredentialsRepository credentialsRep;

    @Mock
    private TransactionRepository transactionRep;

    @Mock
    private AuditLogsRepository logRepository;

    @Mock
    private LedgerRepository ledgerRep;

    @InjectMocks
    private TransactionService txService;

    @Test
    void deposit() {
        // 1. Arrange
        DepositRequest request = AccountTestData.validDepRequest(); // Amount 1000

        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.activePersonAccount();

        BigDecimal initialBalance = account.getBalance();
        when(accountRep.findByIdForUpdate(accountNumber))
                        .thenReturn(Optional.of(account));
        // 2. Act
        TransactionResponse response = txService.deposit(accountNumber, request);

        // 3. Assert
        assertNotNull(response);

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRep, times(1)).save(txCaptor.capture());
        Transaction transaction = txCaptor.getValue();

        ArgumentCaptor<AuditLogs> logCaptor = ArgumentCaptor.forClass(AuditLogs.class);
        verify(logRepository, times(1)).save(logCaptor.capture());
        AuditLogs log = logCaptor.getValue();

        ArgumentCaptor<FinancialLedger> ledgerCaptor = ArgumentCaptor.forClass(FinancialLedger.class);
        verify(ledgerRep, times(1)).save(ledgerCaptor.capture());
        FinancialLedger ledger = ledgerCaptor.getValue();

        assertEquals(initialBalance.add(request.amount()), account.getBalance());
        assertEquals(request.amount(), transaction.getAmount());
        assertEquals(accountNumber, transaction.getRecipient().getAccountNumber());
        assertEquals(accountNumber, response.recipientAccount());
        assertEquals(request.amount(), response.amount());
        assertEquals(request.amount(), log.getAmount());
        assertEquals(request.amount(), ledger.getAmount());
        assertEquals(TransactionType.DEPOSIT, response.type());
        assertEquals(TransactionStatus.APPROVED, response.status());
        assertEquals(response.type(), log.getType());
        assertEquals(response.type(), transaction.getType());
        assertEquals(response.type(), ledger.getType());
        assertEquals(transaction.getId(), log.getTransactionId());
        assertEquals(transaction.getId(), ledger.getTransaction().getId());
        assertEquals(accountNumber, ledger.getRecipient().getAccountNumber());
        assertEquals(accountNumber, Long.valueOf(log.getRecipientAccount()));

        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);
    }

    @Test
    void deposit_ShouldThrow_ResourceNotFoundException() {
        // 1. Arrange
        DepositRequest request = AccountTestData.validDepRequest();
        Long invalidAccNumber = AccountTestData.wrongAccNumber;

        when(accountRep.findByIdForUpdate(invalidAccNumber)).thenReturn(Optional.empty());
        // 2. Act 3. Assert
        assertThrows(ResourceNotFoundException.class, () ->
                txService.deposit(invalidAccNumber, request));

        verify(accountRep, times(1)).findByIdForUpdate(invalidAccNumber);
        verifyNoInteractions(transactionRep, ledgerRep);
    }

    @Test
    void deposit_ShouldThrow_InvalidAccountStatusException_WhenAccountIsFrozen() {
        // 1. Arrange
        DepositRequest request = AccountTestData.validDepRequest();
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.frozenPersonAccount(); // FROZEN ACCOUNT
        BigDecimal initialBalance = account.getBalance();

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));
        // 2. Act // 3. Assert
        assertThrows(InvalidAccountStatusException.class, () ->
                txService.deposit(accountNumber, request));
        assertEquals(initialBalance, account.getBalance());

        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);
        verifyNoInteractions(transactionRep, ledgerRep);

    }

    @Test
    void withdraw() {
        // 1. Arrange
        WithdrawRequest request = AccountTestData.validWithdrawRequest(); // 1000 withdraw attempt
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.activePersonAccount(); // 12.000 balance
        BigDecimal initialBalance = account.getBalance();

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));

        // 2. Act
        TransactionResponse response = txService.withdraw(accountNumber, request);

        // 3. Assert
        assertNotNull(response);

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRep, times(1)).save(txCaptor.capture());
        Transaction tx = txCaptor.getValue();


        ArgumentCaptor<AuditLogs> logCaptor = ArgumentCaptor.forClass(AuditLogs.class);
        verify(logRepository, times(1)).save(logCaptor.capture());
        AuditLogs log = logCaptor.getValue();

        ArgumentCaptor<FinancialLedger> ledgerCaptor = ArgumentCaptor.forClass(FinancialLedger.class);
        verify(ledgerRep, times(1)).save(ledgerCaptor.capture());
        FinancialLedger ledger = ledgerCaptor.getValue();

        assertEquals(initialBalance.subtract(request.amount()), account.getBalance());
        assertEquals(TransactionStatus.APPROVED, response.status());
        assertEquals(TransactionStatus.APPROVED, tx.getStatus());
        assertEquals(TransactionType.WITHDRAW, response.type());
        assertEquals(TransactionType.WITHDRAW, ledger.getType());
        assertEquals(TransactionType.WITHDRAW, log.getType());
        assertEquals(accountNumber, tx.getSender().getAccountNumber());
        assertEquals(accountNumber, response.senderAccount());
        assertEquals(accountNumber, ledger.getSender().getAccountNumber());
        assertEquals(accountNumber, Long.valueOf(log.getSenderAccount()));
        assertEquals(request.amount(), response.amount());
        assertEquals(request.amount(), tx.getAmount());
        assertEquals(request.amount(), ledger.getAmount());
        assertEquals(request.amount(), log.getAmount());


        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);
    }

    @Test
    void withdraw_ShouldThrow_InsufficientBalanceException() {
        // 1. Arrange
        WithdrawRequest request = AccountTestData.highWithdrawRequest(); // 1000000000 withdraw attempt
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.activePersonAccount(); // 12.000 balance
        BigDecimal initialBalance = account.getBalance();

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));

        // 2. Act 3. Assert
        assertThrows(InsufficientBalanceException.class, () ->
                txService.withdraw(accountNumber, request));
        assertEquals(initialBalance, account.getBalance());

        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);
        verifyNoInteractions(ledgerRep);
    }

    @Test
    void withdraw_ShouldThrow_ResourceNotFoundException() {
        // 1. Assert
        WithdrawRequest request = AccountTestData.validWithdrawRequest();
        Long invalidAccNumber = AccountTestData.wrongAccNumber;

        when(accountRep.findByIdForUpdate(invalidAccNumber)).thenReturn(Optional.empty());
        // 2. Act 3. Assert
        assertThrows(ResourceNotFoundException.class, () ->
                txService.withdraw(invalidAccNumber, request));

        verify(accountRep, times(1)).findByIdForUpdate(invalidAccNumber);
        verifyNoInteractions(transactionRep, ledgerRep);
    }

    @Test
    void withdraw_ShouldThrow_InvalidAccountStatusException_WhenFrozenAccount() {
        // 1. Arrange
        WithdrawRequest request = AccountTestData.validWithdrawRequest();
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.frozenPersonAccount();

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));

        // 2. Act 3. Assert
        assertThrows(InvalidAccountStatusException.class, () ->
                txService.withdraw(accountNumber, request));

        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);
        verifyNoInteractions(transactionRep, ledgerRep);
    }



    @Test
    void transfer() {
    }

    @Test
    void newCardPayment() {
    }
}