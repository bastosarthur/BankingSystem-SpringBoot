package org.example.services;

import org.example.dto.requests.LoginRequest;
import org.example.dto.responses.AccountCreationResponse;
import org.example.dto.responses.BalanceResponse;
import org.example.dto.responses.LoginResponse;
import org.example.entities.Account;
import org.example.entities.AccountCredentials;
import org.example.enums.AccountType;
import org.example.exceptions.InvalidDocumentException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.repositories.AccountCredentialsRepository;
import org.example.repositories.AccountRepository;
import org.example.testdata.AccountTestData;
import org.example.utility.AccountValidator;
import org.example.utility.CardNumberGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRep;

    @Mock
    private AccountCredentialsRepository credentialsRep;

    @Mock
    private AccountValidator accValidator;

    @Mock
    private CardNumberGenerator cardGenerator;

    @InjectMocks
    private AccountService accountService;


    @Test
    void createAccount() {
        // 1. Arrange
        String fakeCard = "4000123456789010";

        when(cardGenerator.generateUniqueCardNumber()).thenReturn(fakeCard);

        // 2. Act
        AccountCreationResponse response = accountService.createAccount(AccountTestData.validPersonRequest());

        // 3. Assert
        assertNotNull(response);

        verify(accValidator, times(1)).validate(AccountTestData.validPersonRequest());
        verify(cardGenerator, times(1)).generateUniqueCardNumber();

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRep, times(1)).save(accountCaptor.capture());
        Account savedAccount = accountCaptor.getValue();
        assertEquals(fakeCard, savedAccount.getCardNumber());

        ArgumentCaptor<AccountCredentials> credCaptor = ArgumentCaptor.forClass(AccountCredentials.class);
        verify(credentialsRep, times(1)).save(credCaptor.capture());
        AccountCredentials savedCreds = credCaptor.getValue();
        assertNotEquals(AccountTestData.validPersonRequest().password(), savedCreds.getHashedPassword());
    }

    @Test
    void createAccount_ShouldThrowException_WhenValidationFails() {
        // 1. ARRANGE
        // Since accValidator is a @Mock and validate() returns void,
        // we tell Mockito: "When validate(request) is called, throw this exception."
        doThrow(new InvalidDocumentException())
                .when(accValidator).validate(AccountTestData.invalidDocumentPersonRequest());

        // 2. ACT & 3. ASSERT
        // assertThrows runs the lambda () -> ... and PASSES only if InvalidDocumentException is thrown.

        assertThrows(InvalidDocumentException.class, () -> {
            accountService.createAccount(AccountTestData.invalidDocumentPersonRequest());
        });

        // Proves that when validation failed, the method stopped immediately
        // and never called the card generator or touched either repository.
        verifyNoInteractions(cardGenerator, accountRep, credentialsRep);
    }

    @Test
    void accountLogin() {
        // 1. Arrange
        LoginRequest request = AccountTestData.validLoginRequest();
        Account account = AccountTestData.activePersonAccount();
        AccountCredentials credentials = AccountTestData.validCredentials();


        when(accountRep.findByCpfOrCnpj(AccountTestData.validLoginRequest().document()))
                .thenReturn(Optional.of(account));
        when(credentialsRep.findById(account.getAccountNumber()))
                .thenReturn(Optional.of(credentials));

        // 2. Act
        LoginResponse response = accountService.accountLogin(request);

        // 3. Assert
        assertNotNull(response);
        assertEquals(request.document(), response.document());
        assertEquals(account.getAccountNumber(), credentials.getCustomerId());
        assertEquals(account.getAccountNumber(), response.accountNumber());
        assertEquals(AccountType.PERSON, response.type());
        assertTrue(BCrypt.checkpw(request.password(), credentials.getHashedPassword()));

        verify(accountRep, times(1)).findByCpfOrCnpj(request.document());
        verify(credentialsRep, times(1)).findById(account.getAccountNumber());
    }

    @Test
    void accountBalance() {
        // 1. Arrange
        Long correctAccNumber = AccountTestData.correctAccNumber;
        BalanceResponse mockResponse = new BalanceResponse(BigDecimal.valueOf(15000.00));

        when(accountRep.accountBalance(AccountTestData.correctAccNumber))
                .thenReturn(Optional.of(mockResponse));

        // 2. Act
        BalanceResponse result = accountService.accountBalance(correctAccNumber);

        // 3. Assert
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(15000.00), result.balance());

        verify(accountRep, times(1)).accountBalance(correctAccNumber);
    }

    @Test
    void accountBalance_ShouldThrow_ResourceNotFoundException() {
        // 1. Arrange
        BalanceResponse mockResponse = new BalanceResponse(BigDecimal.valueOf(15000.00));

        when(accountRep.accountBalance(AccountTestData.wrongAccNumber))
                .thenReturn(Optional.empty());


        // 2. Act & 3. Assert
        assertThrows(ResourceNotFoundException.class, () ->
                accountService.accountBalance(AccountTestData.wrongAccNumber));

        verify(accountRep, times(1)).accountBalance(AccountTestData.wrongAccNumber);
    }

}