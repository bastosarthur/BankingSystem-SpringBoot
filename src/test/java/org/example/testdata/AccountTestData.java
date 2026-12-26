package org.example.testdata;

import org.example.dto.requests.CreateAccountRequest;
import org.example.dto.requests.DepositRequest;
import org.example.dto.requests.LoginRequest;
import org.example.entities.Account;
import org.example.entities.AccountCredentials;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;

public class AccountTestData {

    public static Long correctAccNumber = 12345678L;
    public static Long wrongAccNumber = 12345610L;

    public static LoginRequest validLoginRequest() {
        return new LoginRequest(
                "10716611406",
                "Arthur123*");
    }

    public static CreateAccountRequest validPersonRequest() {
        return new CreateAccountRequest(
                "Arthur Bastos",
                "12345678910",
                "arthur@gmail.com",
                "81981818181",
                AccountType.PERSON,
                "Arthur123*"
        );
    }

    public static CreateAccountRequest invalidDocumentPersonRequest() {
        return new CreateAccountRequest(
                "Arthur Bastos",
                "12345678910111090909",
                "arthur@gmail.com",
                "81981818181",
                AccountType.PERSON,
                "Arthur123*"
        );
    }

    // Mutable Entities MUST be methods so each test gets a fresh copy
    public static Account activePersonAccount() {
        Account account = new Account(
                AccountType.PERSON,
                AccountStatus.ACTIVE,
                "10716611406",
                "Arthur Rocha",
                "arthur@gmail.com",
                "819813555792",
                "121212122121212"
        );
        account.setAccountNumber(12345678L);
        account.setBalance(BigDecimal.valueOf(12000.00));
        return account;
    }

    public static Account frozenPersonAccount() {
        Account account = new Account(
                AccountType.PERSON,
                AccountStatus.FROZEN,
                "10716611406",
                "Arthur Rocha",
                "arthur@gmail.com",
                "819813555792",
                "121212122121212"
        );
        account.setAccountNumber(12345678L);
        account.setBalance(BigDecimal.valueOf(12000.00));
        return account;
    }

    // Mutable Entities MUST be methods so each test gets a fresh copy
    public static Account repositoryActivePersonAccountFor() {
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
        return account;
    }

    public static AccountCredentials validCredentials() {
        return new AccountCredentials(
                12345678L,
                BCrypt.hashpw("Arthur123*", BCrypt.gensalt()));
    }

    public static DepositRequest validDepRequest() {
        return new DepositRequest(
                BigDecimal.valueOf(1000));
    }

    public static DepositRequest highDepRequest() {
        return new DepositRequest(
                BigDecimal.valueOf(10000000));
    }
}
