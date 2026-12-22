package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.example.dto.requests.CreateAccountRequest;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "accounts", schema = "banking")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_number")
    private Long accountNumber;

    @Column(name = "cpf", updatable = false, length = 11, unique = true)
    private String cpf;

    @Column(name = "cnpj", length = 14, unique = true)
    private String cnpj;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "phone", unique = true, nullable = false)
    private String phone;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", nullable = false)
    private AccountType type;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false)
    private AccountStatus status;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "card_number", length = 16, unique = true)
    private String cardNumber;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "frozen_at")
    private LocalDateTime frozenAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;


    protected Account() {}

    public Account(AccountType type, AccountStatus status, String document, String name,
                   String email, String phone, String cardNumber) {
        this.type = type;
        this.status = status;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.cardNumber = cardNumber;

        if (type == AccountType.PERSON) {
            this.cpf = document;
        } else if (type == AccountType.BUSINESS) {
            this.cnpj = document;
        }
    }

    public Account(CreateAccountRequest request) {
        this.type = request.type();
        this.status = AccountStatus.ACTIVE;
        this.name = request.name();
        this.email = request.email();
        this.phone = request.phone();

        if (type == AccountType.PERSON) {
            this.cpf = request.document();
        } else if (type == AccountType.BUSINESS) {
            this.cnpj = request.document();
        }
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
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

    public LocalDateTime getFrozenAt() {
        return frozenAt;
    }

    public void setFrozenAt(LocalDateTime newFrozenAt) {
        this.frozenAt = newFrozenAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime newClosedAt) {
        this.closedAt = newClosedAt;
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
