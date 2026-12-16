package org.example.dto;

public class ValidationPatterns {

    public static final String NAME_REGEX =
            "^[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}]" +
                    "[\\p{Ll}]*)*(?: (?:da|de|do|das|dos|e|[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}][\\p{Ll}]*)*))*$";
    public static final String EMAIL_REGEX = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    public static final String PASSWORD_REGEX = "^(?=.*[A-Z])\\S{8,72}$";
    public static final String DOCUMENT_REGEX = "^(\\d{11}|\\d{14})$";
    public static final String PHONE_REGEX = "^[1-9]{2}9[0-9]{8}$";
    public static final String ACC_NUMBER_REGEX = "^[1-9]\\d{7}$";
    public static final String PAYMENT_STATUS_REGEX = "^(?i)(PENDING|APPROVED|FAILED)$";
    public static final String PAY_REQUEST_STATUS_REGEX = "^(?i)(PENDING|PAID|EXPIRED)$";
    public static final String ACCOUNT_TYPE_REGEX = "^(?i)(PERSON|BUSINESS";


    public static final String INVALID_NAME_FORMAT_MESSAGE = "Error: Invalid name format.";
    public static final String INVALID_BUSINESS_NAME_FORMAT_MESSAGE = "Error: Invalid company name format.";
    public static final String INVALID_CNPJ_FORMAT_MESSAGE = "Error: Invalid CNPJ format.";
    public static final String INVALID_EMAIL_FORMAT_MESSAGE = "Error: Invalid email format.";
    public static final String INVALID_CPF_FORMAT_MESSAGE = "Error: Invalid CPF format.";
    public static final String INVALID_PHONE_FORMAT_MESSAGE = "Error: Invalid phone format.";
    public static final String INVALID_ACCOUNT_FORMAT_MESSAGE = "Error: Invalid account number format.";
    public static final String INVALID_NEW_PASSWORD_FORMAT_MESSAGE = "Error: Invalid new password format.";
    public static final String INVALID_CREDENTIALS_MESSAGE = "Invalid credentials. Please try again.";
    public static final String INCOMPLETE_REQUEST_MESSAGE = "Incomplete request";
    public static final String INVALID_ACCOUNT_TYPE = "Invalid account type.";
}
