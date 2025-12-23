package com.example.bankcards.service.transaction;

import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.NotSameCardOwnerException;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CheckSameCardOwner {
    private final CardRepository cardRepository;

    public void check(Card from, Card to) {
        String authEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!from.getOwner().getEmail().equals(authEmail)) {
            throw new AccessDeniedException("Вы не можете списывать деньги с чужой карты");
        }

        if (!from.getOwner().getId().equals(to.getOwner().getId())) {
            throw new NotSameCardOwnerException("Карта получателя должна принадлежать вам");
        }
    }
}