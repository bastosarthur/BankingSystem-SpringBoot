package org.example.dto.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.entities.Account;
import org.example.enums.AccountStatus;
import org.example.enums.AccountType;
import java.math.BigDecimal;

@JsonPropertyOrder({
        "accountNumber",
        "status",
        "type",
        "document",
        "cardNumber",
        "balance"
})

public record AccountCreationResponse(

        Long accountNumber,
        AccountStatus status,
        AccountType type,
        String document,
        String cardNumber,
        BigDecimal balance) {

    public AccountCreationResponse(Account account) {
        this(
                account.getAccountNumber(),
                account.getStatus(),
                account.getType(),
                account.getType() == AccountType.PERSON ? account.getCpf() : account.getCnpj(),
                account.getCardNumber(),
                account.getBalance()
        );
    }
}
