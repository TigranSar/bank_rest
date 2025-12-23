package com.example.bankcards.service.transaction;

import com.example.bankcards.dto.transaction.TransactionDto;
import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.InvalidAmountException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.util.TransactionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private CardRepository cardRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private CheckSameCardOwner checkSameCardOwner;
    @Mock private CheckValidAmount checkValidAmount;
    @Mock private CheckCardStatus checkCardStatus;
    @Mock private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionService transactionService;

    private Card fromCard;
    private Card toCard;
    private TransactionDto dto;

    @BeforeEach
    void setUp() {
        fromCard = Card.builder().cardNumber("1111").balance(new BigDecimal("1000")).build();
        toCard = Card.builder().cardNumber("2222").balance(new BigDecimal("500")).build();
        dto = new TransactionDto("1111", "2222", new BigDecimal("100"));
    }

    @Test
    void transferMoney_Success() {
        when(cardRepository.findByCardNumber("1111")).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByCardNumber("2222")).thenReturn(Optional.of(toCard));
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(new TransactionResponse());

        TransactionResponse result = transactionService.transferMoney(dto);

        assertEquals(new BigDecimal("900"), fromCard.getBalance());
        assertEquals(new BigDecimal("600"), toCard.getBalance());

        verify(checkSameCardOwner).check(fromCard, toCard);
        verify(checkValidAmount).check(fromCard, toCard, dto.getAmount());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transferMoney_ShouldFail_WhenInsufficientFunds() {
        when(cardRepository.findByCardNumber("1111")).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByCardNumber("2222")).thenReturn(Optional.of(toCard));

        doThrow(new InvalidAmountException("Недостаточно средств"))
                .when(checkValidAmount).check(any(), any(), any());

        assertThrows(InvalidAmountException.class, () -> transactionService.transferMoney(dto));

        assertEquals(new BigDecimal("1000"), fromCard.getBalance());
        verify(transactionRepository, never()).save(any());
    }
}