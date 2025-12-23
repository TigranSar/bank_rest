package com.example.bankcards.service;

import com.example.bankcards.exception.CardNumberGenerationException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.card.CardNumberGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardNumberGeneratorTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private SecureRandom random;

    @InjectMocks
    private CardNumberGenerator cardNumberGenerator;

    @Test
    void generate_ShouldReturnValidLuhnNumber_WhenUnique() {
        when(random.nextInt(10)).thenReturn(1, 2, 3, 4, 5, 1, 2, 3, 4, 5, 1, 2, 3, 4, 5);
        when(cardRepository.existsByCardNumber(anyString())).thenReturn(false);
        String result = cardNumberGenerator.generate();
        assertEquals(16, result.length());
        assertDoesNotThrow(() -> validateLuhn(result));
        verify(cardRepository, times(1)).existsByCardNumber(anyString());
    }

    @Test
    void generate_ShouldThrowException_WhenNoUniqueFoundAfter10Attempts() {
        when(cardRepository.existsByCardNumber(anyString())).thenReturn(true);
        assertThrows(CardNumberGenerationException.class, () -> cardNumberGenerator.generate());
    }

    // Вспомогательный метод для проверки алгоритма Луна в тесте
    private void validateLuhn(String number) {
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = Character.getNumericValue(number.charAt(number.length() - 1 - i));
            if (i % 2 != 0) {
                digit *= 2;
                if (digit > 9) digit -= 9;
            }
            sum += digit;
        }
        assertTrue(sum % 10 == 0, "Число не проходит проверку по алгоритму Луна");
    }
}
