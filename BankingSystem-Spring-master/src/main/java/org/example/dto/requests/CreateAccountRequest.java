package org.example.dto.requests;

import org.example.dto.ValidationPatterns;
import org.example.enums.AccountType;
import jakarta.validation.constraints.*;

public class CreateAccountRequest {

    @NotBlank(message = ValidationPatterns.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ValidationPatterns.INVALID_NAME_FORMAT_MESSAGE)
    private String name;

    @Pattern(regexp = ValidationPatterns.DOCUMENT_REGEX, message = ValidationPatterns.INVALID_CPF_FORMAT_MESSAGE)
    private String document;

    @NotBlank(message = ValidationPatterns.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ValidationPatterns.INVALID_EMAIL_FORMAT_MESSAGE)
    private String email;

    @NotBlank(message = ValidationPatterns.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ValidationPatterns.INVALID_PHONE_FORMAT_MESSAGE)
    private String phone;

    @NotBlank(message = ValidationPatterns.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.ACCOUNT_TYPE_REGEX, message = ValidationPatterns.INVALID_ACCOUNT_TYPE)
    private AccountType type;

    @NotBlank(message = ValidationPatterns.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    private String password;


    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getDocument() {
        return document;
    }

    public void setDocument(String newDocument) {
        this.document = newDocument;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String newEmail) {
        this.email = newEmail;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String newPhone) {
        this.phone = newPhone;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType newType) {
        this.type = newType;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    public static class AccRequest {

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
}
