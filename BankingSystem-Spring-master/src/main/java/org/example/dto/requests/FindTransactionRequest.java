package org.example.dto.requests;

import java.time.LocalDate;

public class FindTransactionRequest {

    private int accountNumber;
    private int transactionId;
    private LocalDate date;

    protected FindTransactionRequest() {}

    public int getAccountNumber() {
        return accountNumber;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setAccountNumber(int newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public void setTransactionId(int newTransactionId) {
        this.transactionId = newTransactionId;
    }

    public void setDate(LocalDate newDate) {
        this.date = newDate;
    }
}
