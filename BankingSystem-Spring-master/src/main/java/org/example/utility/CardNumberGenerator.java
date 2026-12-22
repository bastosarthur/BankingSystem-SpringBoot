package org.example.utility;

import java.security.SecureRandom;
import org.example.repositories.AccountRepository;
import org.springframework.stereotype.Component;

@Component
public class CardNumberGenerator {

    private final AccountRepository accountRep;

    public CardNumberGenerator(AccountRepository accountRep) {
        this.accountRep = accountRep;
    }

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String BIN_PREFIX = "415301"; // 6-digit Bank Identification Number (e.g., Visa-like)

    public String generateUniqueCardNumber() {
        String cardNumber;
        do {
            StringBuilder sb = new StringBuilder(BIN_PREFIX);

            // Generate next 9 random digits (total 15 digits before check digit)
            for (int i = 0; i < 9; i++) {
                sb.append(SECURE_RANDOM.nextInt(10));
            }

            // Calculate and append the 16th Luhn check digit
            int sum = 0;
            boolean alternate = true;
            for (int i = sb.length() - 1; i >= 0; i--) {
                int n = Character.getNumericValue(sb.charAt(i));
                if (alternate) {
                    n *= 2;
                    if (n > 9) {
                        n -= 9;
                    }
                }
                sum += n;
                alternate = !alternate;
            }

            int checkDigit = (10 - (sum % 10)) % 10;
            sb.append(checkDigit);
            cardNumber = sb.toString();

        } while (accountRep.existsByCardNumber(cardNumber));

        return cardNumber;
    }
}
