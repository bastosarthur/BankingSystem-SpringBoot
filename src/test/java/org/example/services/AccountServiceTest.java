package org.example.services;

import org.example.dto.requests.CreateAccountRequest;
import org.example.dto.requests.LoginRequest;
import org.example.dto.responses.AccountCreationResponse;
import org.example.dto.responses.BalanceResponse;
import org.example.dto.responses.LoginResponse;
import org.example.entities.Account;
import org.example.entities.AccountCredentials;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import org.example.exceptions.InvalidDocumentException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.repositories.AccountCredentialsRepository;
import org.example.repositories.AccountRepository;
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
        CreateAccountRequest request = new CreateAccountRequest(
            "Arthur Bastos",
            "12345678910111090909",
            "arthur@gmail.com",
            "81981818181",
            AccountType.PERSON,
            "Arthur123*"
        );
        String fakeCard = "4000123456789010";
        when(cardGenerator.generateUniqueCardNumber()).thenReturn(fakeCard);

        // 2. Act
        AccountCreationResponse response = accountService.createAccount(request);

        // 3. Assert
        assertNotNull(response);

        verify(accValidator, times(1)).validate(request);
        verify(cardGenerator, times(1)).generateUniqueCardNumber();

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRep, times(1)).save(accountCaptor.capture());
        Account savedAccount = accountCaptor.getValue();
        assertEquals(fakeCard, savedAccount.getCardNumber());

        ArgumentCaptor<AccountCredentials> credCaptor = ArgumentCaptor.forClass(AccountCredentials.class);
        verify(credentialsRep, times(1)).save(credCaptor.capture());
        AccountCredentials savedCreds = credCaptor.getValue();
        assertNotEquals(request.password(), savedCreds.getHashedPassword());
    }

    @Test
    void accountLogin() {
        // 1. Arrange
        LoginRequest request = new LoginRequest(
                "10716611406",
                "Arthur123*"
        );

        // Account that the mocked repository will "find"
        Account account = new Account(
                AccountType.PERSON,
                AccountStatus.ACTIVE,
                "10716611406",
                "Arthur Rocha",
                "arthur@gmail.com",
                "819813555792",
                "121212122121212"
        );
        account.setBalance(BigDecimal.valueOf(12000.00));
        account.setAccountNumber(12345678L);

        // Credentials the mocked repository will "find"
        AccountCredentials credentials = new AccountCredentials(
                12345678L,
                BCrypt.hashpw("Arthur123*", BCrypt.gensalt())
        );
        String hashedPassword = credentials.getHashedPassword();

        when(accountRep.findByCpfOrCnpj(request.document()))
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
        Long correctAccount = 12345678L;
        BalanceResponse mockResponse = new BalanceResponse(BigDecimal.valueOf(15000.00));

        when(accountRep.accountBalance(correctAccount))
                .thenReturn(Optional.of(mockResponse));

        // 2. Act
        BalanceResponse result = accountService.accountBalance(correctAccount);


        // 3. Assert
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(15000.00), result.balance());

        verify(accountRep, times(1)).accountBalance(correctAccount);
    }

    @Test
    void accountBalance_ShouldThrow_ResourceNotFoundException() {
        // 1. Arrange
        Long wrongAccount = 12345677L;
        BalanceResponse mockResponse = new BalanceResponse(BigDecimal.valueOf(15000.00));

        when(accountRep.accountBalance(wrongAccount))
                .thenReturn(Optional.empty());


        // 2. Act & 3. Assert
        assertThrows(ResourceNotFoundException.class, () -> accountService.accountBalance(wrongAccount));

        verify(accountRep, times(1)).accountBalance(wrongAccount);
    }


    @Test
    void createAccount_ShouldThrowException_WhenValidationFails() {
        // 1. ARRANGE
        CreateAccountRequest request = new CreateAccountRequest(
                "Arthur Bastos",
                "12345678910111698969", // invalid length document
                "arthur@gmail.com",
                "81981818181",
                AccountType.PERSON,
                "Arthur123*"
        );

        // Since accValidator is a @Mock and validate() returns void,
        // we tell Mockito: "When validate(request) is called, throw this exception."
        doThrow(new InvalidDocumentException())
                .when(accValidator).validate(request);

        // 2. ACT & 3. ASSERT
        // assertThrows runs the lambda () -> ... and PASSES only if InvalidDocumentException is thrown.
        assertThrows(InvalidDocumentException.class, () -> {
            accountService.createAccount(request);
        });

        // Proves that when validation failed, the method stopped immediately
        // and never called the card generator or touched either repository.
        verifyNoInteractions(cardGenerator, accountRep, credentialsRep);
    }
}