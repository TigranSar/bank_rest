package com.example.bankcards.service.card;

import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.BalanceNotEmptyException;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component
public class CheckCardEmptiness {
    public void check(Card card) {
        if (card.getBalance().compareTo(BigDecimal.ZERO) > 0)
            throw new BalanceNotEmptyException("Нельзя удалить карту с положительным балансом. Сначала выведите средства.");
    }
}