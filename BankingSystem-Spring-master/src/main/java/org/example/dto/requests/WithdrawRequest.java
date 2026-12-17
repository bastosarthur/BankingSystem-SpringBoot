package org.example.dto.requests;
import jakarta.validation.constraints.*;
import org.example.exceptions.ErrorMessages;

import java.math.BigDecimal;

public class WithdrawRequest {

    @NotBlank(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Positive(message = ErrorMessages.INVALID_AMOUNT)
    @Digits(integer = 13, fraction = 2, message = ErrorMessages.INVALID_AMOUNT)
    private BigDecimal amount;

    private WithdrawRequest() {}

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }
}
