package org.example.miniraporkayit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TcknValidator implements ConstraintValidator<ValidTckn, String> {

    @Override
    public boolean isValid(String tckn, ConstraintValidatorContext context) {

        if (tckn == null || tckn.isBlank()) {
            return true;
        }

        // 2. Format kontrolü (Sizin yazdığınız kısım - Sadece regex kontrolü kaldı)
        if (!tckn.matches("[1-9][0-9]{10}")) {
            return false;
        }

        int[] digits = tckn.chars()
                .map(c -> c - '0')
                .toArray();

        int oddSum = digits[0] + digits[2]
                + digits[4] + digits[6] + digits[8];

        int evenSum = digits[1] + digits[3]
                + digits[5] + digits[7];

        int tenthDigit = (oddSum * 7 - evenSum) % 10;

        if (tenthDigit < 0) {
            tenthDigit += 10;
        }

        if (digits[9] != tenthDigit) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 10; i++) {
            sum += digits[i];
        }

        return digits[10] == sum % 10;
    }
}