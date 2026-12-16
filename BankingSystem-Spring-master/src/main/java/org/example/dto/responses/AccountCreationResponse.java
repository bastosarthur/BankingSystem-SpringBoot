package org.example.dto.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.entities.Account;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import java.math.BigDecimal;

@JsonPropertyOrder({
        "accountNumber",
        "status",
        "document",
        "cardNumber",
        "balance"
})

public class AccountCreationResponse {

    private Long accountNumber;
    private AccountStatus status;
    private String document;
    private String cardNumber;
    private BigDecimal balance;

    public AccountCreationResponse() {}

    public AccountCreationResponse(Account account) {
        this.accountNumber = account.getAccountNumber();
        this.document = account.getType() == AccountType.PERSON ? account.getCpf() : account.getCnpj();
        this.cardNumber = account.getCreditCard();
        this.balance = account.getBalance();
        this.status = account.getStatus();
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public String getDocument() {
        return document;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setAccountNumber(Long newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public void setDocument(String newDocument) {
        this.document = newDocument;
    }

    public void setBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String newCardNumber) {
        this.cardNumber = newCardNumber;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus newStatus) {
        this.status = newStatus;
    }
}
