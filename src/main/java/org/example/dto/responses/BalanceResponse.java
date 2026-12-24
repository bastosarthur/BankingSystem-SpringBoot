package org.example.dto.responses;

import java.math.BigDecimal;

public record BalanceResponse(
        BigDecimal balance
) {
}
