package org.example.dto.requests;

public class LoginRequest {

    private int accountNumber;

    private String password;

    private LoginRequest() {}

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setAccountNumber(int newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
