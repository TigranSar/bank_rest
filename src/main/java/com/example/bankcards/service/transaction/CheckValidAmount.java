package com.example.bankcards.service.transaction;

import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.InvalidAmountException;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;


@Component
public class CheckValidAmount {
    public void check(Card from, Card to, BigDecimal amount) {
        if (from.getBalance().compareTo(amount) < 0)
            throw new InvalidAmountException("На вашем счету недостаточно средств");
    }
}