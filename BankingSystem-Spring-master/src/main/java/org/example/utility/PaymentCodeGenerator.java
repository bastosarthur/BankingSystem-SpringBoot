package org.example.utility;

import org.example.enums.PaymentMethod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.UUID;

public final class PaymentCodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PaymentCodeGenerator() {
    }

    public static String generate(
            PaymentMethod method,
            BigDecimal amount,
            Long paymentRequestId,
            Long recipientAccount
    ) {
        return switch (method) {
            case PIX -> generatePixCode(amount, paymentRequestId, recipientAccount);
            case BOLETO -> generateBoletoLine(amount, paymentRequestId, recipientAccount);
            default -> throw new IllegalArgumentException("Payment code generation not supported for method: " + method);
        };
    }

    // Pix "Copia e Cola": embeds recipientAccount in the key/merchant section and paymentRequestId in field 62 (txId)
    private static String generatePixCode(BigDecimal amount, Long paymentRequestId, Long recipientAccount) {
        String formattedAmount = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String txId = "PR" + paymentRequestId; // e.g., PR42
        String recipientStr = String.valueOf(recipientAccount);
        String crcPlaceholder = String.format("%04X", RANDOM.nextInt(0x10000));

        return "000201"
                + "26" + String.format("%02d", 22 + recipientStr.length())
                + "0014BR.GOV.BCB.PIX01" + String.format("%02d", recipientStr.length()) + recipientStr
                + "520400005303986"
                + "54" + String.format("%02d", formattedAmount.length()) + formattedAmount
                + "5802BR5913BANKINGSYSTEM6006RECIFE"
                + "62" + String.format("%02d", 4 + txId.length()) + "05" + String.format("%02d", txId.length()) + txId
                + "6304" + crcPlaceholder;
    }

    // Boleto "Linha Digitável": keeps the 47-digit format, embedding recipientAccount and paymentRequestId
    private static String generateBoletoLine(BigDecimal amount, Long paymentRequestId, Long recipientAccount) {
        long cents = amount.multiply(BigDecimal.valueOf(100)).longValueExact();
        String recipientPart = String.format("%08d", recipientAccount % 100_000_000L);
        String requestIdPart = String.format("%010d", paymentRequestId % 10_000_000_000L);

        // Uses last 10 digits for cents, embeds recipientAccount & paymentRequestId across the middle blocks
        return String.format("%05d.%05d %s.%s %05d.%06d %d %04d%010d",
                RANDOM.nextInt(100000),
                RANDOM.nextInt(100000),
                recipientPart.substring(0, 5),
                recipientPart.substring(5) + requestIdPart.substring(0, 3),
                Integer.parseInt(requestIdPart.substring(3, 8)),
                RANDOM.nextInt(1000000),
                RANDOM.nextInt(10),
                RANDOM.nextInt(10000),
                cents % 10_000_000_000L
        );
    }
}