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
    public static final String CARD_NUMBER_REGEX = "^[1-9]{1}[0-9]{15}$";
    public static final String PAYMENT_METHOD_REGEX = "^PIX|BOLETO$";
}
