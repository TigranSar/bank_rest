package com.example.bankcards.service.transaction;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.exception.CardInactiveException;
import org.springframework.stereotype.Component;

@Component
public class CheckCardStatus {
    public void check(Card from, Card to) {
        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE)
            throw new CardInactiveException("Неактивная карта");
    }
}
