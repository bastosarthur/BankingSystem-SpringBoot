package org.example.dto.responses;

import org.example.entities.Account;
import org.example.enums.*;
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

public record LoginResponse(

    Long accountNumber,
    AccountStatus status,
    AccountType type,
    String document,
    String cardNumber,
    BigDecimal balance,
    LocalDateTime createdAt,
    String email,
    String phone,
    String name) {

    public LoginResponse(Account account) {
        this(
                account.getAccountNumber(),
                account.getStatus(),
                account.getType(),
                account.getType() == AccountType.PERSON ? account.getCpf() : account.getCnpj(),
                account.getCardNumber(),
                account.getBalance(),
                account.getCreatedAt(),
                account.getEmail(),
                account.getPhone(),
                account.getName()
        );
    }
}
