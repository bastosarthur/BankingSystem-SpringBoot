package org.example.dto.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.entities.Account;
import org.example.enums.AccountType;
import java.math.BigDecimal;

@JsonPropertyOrder({
        "accountNumber",
        "cardNumber",
        "balance",
        "document",
})

public class AccountResponse {

    private Long accountNumber;
    private String document;
    private String cardNumber;
    private BigDecimal balance;

    public AccountResponse() {}

    public AccountResponse(Account account) {
        this.accountNumber = account.getAccountNumber();
        this.document = account.getType() == AccountType.PERSON ? account.getCpf() : account.getCnpj();
        this.cardNumber = account.getCreditCard();
        this.balance = account.getBalance();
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
}
