package org.example.dto;

import org.example.entities.Account;

public class CreateAccountRequest {

    private String cpf;

    private String password;

    public CreateAccountRequest() {}

    public String getCpf() {
        return cpf;
    }

    public String getPassword() {
        return password;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }


}
