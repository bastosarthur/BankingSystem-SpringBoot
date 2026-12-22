package org.example.exceptions;

public class InvalidInvestmentAmountException extends RuntimeException {

    public InvalidInvestmentAmountException() {
        super(ErrorMessages.INVALID_INVESTMENT_AMOUNT);
    }
}
