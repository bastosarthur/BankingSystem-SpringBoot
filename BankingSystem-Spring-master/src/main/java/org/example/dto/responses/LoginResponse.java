package org.example.dto.responses;

import org.example.entities.Account;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "accountNumber",
        "status",
        "document",
        "cardNumber",
        "balance",
        "type",
        "createdAt",
        "email",
        "phone",
        "name"
})

public class LoginResponse {

    private Long accountNumber;
    private AccountStatus status;
    private AccountType type;
    private String document;
    private String cardNumber;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private String email;
    private String phone;
    private String name;

    public LoginResponse(Account account) {
        this.accountNumber = account.getAccountNumber();
        this.document = account.getType() == AccountType.PERSON ? account.getCpf() : account.getCnpj();
        this.cardNumber = account.getCreditCard();
        this.balance = account.getBalance();
        this.status = account.getStatus();
        this.createdAt = account.getCreatedAt();
        this.email = account.getEmail();
        this.phone = account.getPhone();
        this.name = account.getName();
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public String getDocument() {
        return document;
    }

    public void setDocument(String newDocument) {
        this.document = newDocument;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType newType) {
        this.type = newType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus newStatus) {
        this.status = newStatus;
    }

    public BigDecimal getBalance() {
        return balance;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String newEmail) {
        this.email = newEmail;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String newPhone) {
        this.phone = newPhone;
    }
}
