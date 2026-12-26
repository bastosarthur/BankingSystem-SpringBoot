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

        verify(accountRep, times(1)).findByIdForUpdate(accountNumber);

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRep, times(1)).save(txCaptor.capture());
        Transaction transaction = txCaptor.getValue();
        assertEquals(request.amount(), transaction.getAmount());
        assertEquals(accountNumber, transaction.getRecipient().getAccountNumber());
        assertEquals(accountNumber, response.recipientAccount());
        assertEquals(request.amount(), response.amount());
        assertEquals(TransactionType.DEPOSIT, response.type());
        assertEquals(TransactionStatus.APPROVED, response.status());
        assertEquals(account.getBalance(), initialBalance.add(request.amount()));

    }

    @Test
    void deposit_ShouldThrow_ResourceNotFoundException() {
        // 1. Arrange
        DepositRequest request = AccountTestData.validDepRequest();
        Long invalidAccNumber = AccountTestData.wrongAccNumber;

        // 2. Act 3. Assert
        assertThrows(ResourceNotFoundException.class, () ->
                txService.deposit(invalidAccNumber, request));

        verifyNoInteractions(transactionRep, ledgerRep);
    }

    @Test
    void deposit_ShouldThrow_InvalidAccountStatusException_WhenAccountIsFrozen() {
        // 1. Arrange
        DepositRequest request = AccountTestData.validDepRequest();
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.frozenPersonAccount(); // FROZEN ACCOUNT

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));
        // 2. Act // 3. Assert
        assertThrows(InvalidAccountStatusException.class, () ->
                txService.deposit(accountNumber, request));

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
        assertEquals(TransactionType.WITHDRAW, response.type());
        assertEquals(accountNumber, tx.getSender().getAccountNumber());
        assertEquals(accountNumber, response.senderAccount());
        assertEquals(request.amount(), response.amount());
        assertEquals(request.amount(), tx.getAmount());
        assertEquals(request.amount(), ledger.getAmount());
        assertEquals(request.amount(), log.getAmount());
    }

    @Test
    void withdraw_ShouldThrow_InsufficientBalanceException() {
        // 1. Arrange
        WithdrawRequest request = AccountTestData.highWithdrawRequest(); // 1000000000 withdraw attempt
        Long accountNumber = AccountTestData.correctAccNumber;
        Account account = AccountTestData.activePersonAccount(); // 12.000 balance

        when(accountRep.findByIdForUpdate(accountNumber))
                .thenReturn(Optional.of(account));

        // 2. Act 3. Assert
        assertThrows(InsufficientBalanceException.class, () ->
                txService.withdraw(accountNumber, request));

        verifyNoInteractions(ledgerRep);
    }

    @Test
    void withdraw_ShouldThrow_ResourceNotFoundException() {
        // 1. Assert
        WithdrawRequest request = AccountTestData.validWithdrawRequest();
        Long accountNumber = AccountTestData.correctAccNumber;

        // 2. Act 3. Assert
        assertThrows(ResourceNotFoundException.class, () ->
                txService.withdraw(accountNumber, request));

        verifyNoInteractions(transactionRep, ledgerRep);
    }



    @Test
    void transfer() {
    }

    @Test
    void newCardPayment() {
    }
}