package org.example.dto;

public class AccRequest {

    private int accountNumber;
    private String cpf;

    protected AccRequest() {}

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getCpf() {
        return cpf;
    }

    public void setAccountNumber(int newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }
}
