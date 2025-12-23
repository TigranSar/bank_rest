package com.example.bankcards.service.card;


import com.example.bankcards.exception.CardNumberGenerationException;
import com.example.bankcards.repository.CardRepository;

import java.security.SecureRandom;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CardNumberGenerator {
    private final CardRepository cardRepository;
    private final SecureRandom random;

    public String generate() {
        for (int i = 0; i < 10; i++) {
            String cardNumber = generateLuhnNumber();
            if (!cardRepository.existsByCardNumber(cardNumber)) {
                return cardNumber;
            }
        }
        throw new CardNumberGenerationException("Невозможно генерировать уникальный номер карточки");
    }


    private String generateLuhnNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10));
        }
        int checkDigit = getCheckDigit(sb.toString());
        sb.append(checkDigit);

        return sb.toString();
    }

    private int getCheckDigit(String number) {
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = Character.getNumericValue(number.charAt(number.length() - 1 - i));
            if (i % 2 == 0) {
                digit *= 2;
                if (digit > 9) digit -= 9;
            }
            sum += digit;
        }
        return (10 - sum % 10) % 10;
    }
}
