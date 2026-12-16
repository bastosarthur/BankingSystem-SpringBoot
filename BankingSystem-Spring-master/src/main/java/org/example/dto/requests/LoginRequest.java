package org.example.dto.requests;

import jakarta.validation.constraints.*;

public class LoginRequest {

    private String document;

    private String password;

    private LoginRequest() {}


    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
