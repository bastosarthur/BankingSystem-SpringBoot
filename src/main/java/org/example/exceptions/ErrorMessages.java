package org.example.exceptions;

public class ErrorMessages {

    // ==================== AUTH & SECURITY ====================
    public static final String ACCESS_DENIED = "Access denied.";
    public static final String INVALID_CREDENTIALS = "Invalid credentials. Please try again.";
    public static final String INVALID_NEW_PASSWORD_FORMAT_MESSAGE = "Error: Invalid new password format.";

    // ==================== REQUEST & GENERAL VALIDATION ====================
    public static final String INCOMPLETE_REQUEST_MESSAGE = "Incomplete request";

    // ==================== REGISTRATION & USER DATA VALIDATION ====================
    public static final String CPF_ALREADY_REGISTERED = "CPF already registered.";
    public static final String CNPJ_ALREADY_REGISTERED = "CNPJ already registered.";
    public static final String EMAIL_ALREADY_REGISTERED = "Email already registered.";
    public static final String PHONE_ALREADY_REGISTERED = "Phone already registered.";
    public static final String DOCUMENT_ALREADY_REGISTERED = "Document already registered.";

    public static final String INVALID_NAME_FORMAT_MESSAGE = "Error: Invalid name format.";
    public static final String INVALID_BUSINESS_NAME_FORMAT_MESSAGE = "Error: Invalid company name format.";
    public static final String INVALID_CPF_FORMAT_MESSAGE = "Error: Invalid CPF format.";
    public static final String INVALID_CNPJ_FORMAT_MESSAGE = "Error: Invalid CNPJ format.";
    public static final String INVALID_EMAIL_FORMAT_MESSAGE = "Error: Invalid email format.";
    public static final String INVALID_PHONE_FORMAT_MESSAGE = "Error: Invalid phone format.";

    // ==================== ACCOUNT RELATED ====================
    public static final String ACCOUNT_NOT_FOUND = "Account not found.";
    public static final String ACCOUNT_FROZEN = "This account is currently frozen. Please contact customer support.";
    public static final String ACCOUNT_CLOSED = "This account is terminated.";
    public static final String INVALID_ACCOUNT_FORMAT_MESSAGE = "Error: Invalid account number format.";
    public static final String INVALID_ACCOUNT_TYPE = "Invalid account type.";
    public static final String INSUFFICIENT_BALANCE = "Insufficient balance.";

    // ==================== TRANSACTIONS & TRANSFERS ====================
    public static final String TRANSACTION_NOT_FOUND = "Transaction not found.";
    public static final String INVALID_PAYMENT_CODE = "Invalid payment code.";
    public static final String INVALID_TRANSACTION_ID_FORMAT = "Invalid transaction ID format.";
    public static final String INVALID_TRANSACTION_TYPE = "Invalid transaction type.";
    public static final String INVALID_AMOUNT = "Invalid transaction amount.";
    public static final String INVALID_INVESTMENT_AMOUNT = "Invalid investment amount.";

    public static final String RECIPIENT_NOT_FOUND = "Recipient account not found.";
    public static final String INVALID_RECIPIENT_FORMAT = "Invalid recipient account format.";
    public static final String INVALID_DOCUMENT_FORMAT_MESSAGE = "Error: Invalid recipient document format.";
    public static final String UNIQUE_RECIPIENT_TRANSFER =
            "Exactly one recipient identifier (phone, email, or account) must be provided.";

    // ==================== CARD & PAYMENT REQUESTS ====================
    public static final String INVALID_CARD_FORMAT = "Invalid card number format.";
    public static final String INVALID_CARD_NUMBER = "Invalid card number.";
    public static final String UNAUTHORIZED = "Payment declined.";
    public static final String EXPIRED = "Payment request expired.";
    public static final String INVALID_PAYMENT_STATUS = "Invalid payment status: must be PENDING";
    public static final String DUPLICATED_PAYMENT_REQUEST = "Duplicated attempt.";

}
