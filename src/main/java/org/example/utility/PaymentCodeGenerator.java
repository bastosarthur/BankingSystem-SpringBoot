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
            UUID externalReference,
            Long recipientAccount
    ) {
        return switch (method) {
            case PIX -> generatePixCode(amount, externalReference, recipientAccount);
            case BOLETO -> generateBoletoLine(amount, externalReference, recipientAccount);
            default -> throw new IllegalArgumentException("Payment code generation not supported for method: " + method);
        };
    }

    // Pix "Copia e Cola": embeds recipientAccount and externalReference (without hyphens) in field 62 (txId)
    private static String generatePixCode(BigDecimal amount, UUID externalReference, Long recipientAccount) {
        String formattedAmount = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        // Remove hífens para ficar alfanumérico e limita a 25 chars (padrão seguro de txId)
        String txId = externalReference.toString().replace("-", "").substring(0, 25);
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

    // Boleto "Linha Digitável": keeps the 47-digit numeric format, embedding recipientAccount and a numeric slice of externalReference
    private static String generateBoletoLine(BigDecimal amount, UUID externalReference, Long recipientAccount) {
        long cents = amount.multiply(BigDecimal.valueOf(100)).longValueExact();
        String recipientPart = String.format("%08d", recipientAccount % 100_000_000L);

        // Converte os bits mais significativos do UUID em um número positivo de 10 dígitos
        long refNumeric = externalReference.getMostSignificantBits() & Long.MAX_VALUE;
        String refPart = String.format("%010d", refNumeric % 10_000_000_000L);

        return String.format("%05d.%05d %s.%s %05d.%06d %d %04d%010d",
                RANDOM.nextInt(100000),
                RANDOM.nextInt(100000),
                recipientPart.substring(0, 5),
                recipientPart.substring(5) + refPart.substring(0, 3),
                Integer.parseInt(refPart.substring(3, 8)),
                RANDOM.nextInt(1000000),
                RANDOM.nextInt(10),
                RANDOM.nextInt(10000),
                cents % 10_000_000_000L
        );
    }
}