package com.example.bankcards.service.transaction;

import com.example.bankcards.dto.transaction.TransactionDto;
import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.status.TransactionStatus;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.util.TransactionMapper;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final CardRepository cardRepository;
    private final CheckSameCardOwner checkSameCardOwner;
    private final CheckValidAmount checkValidAmount;
    private final CheckCardStatus checkCardStatus;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Transactional
    @PreAuthorize("hasRole('USER')")
    public TransactionResponse transferMoney(TransactionDto transactionDto) {
        Card fromCard = cardRepository.findByCardNumber(transactionDto.getFromCard()).orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

        Card toCard = cardRepository.findByCardNumber(transactionDto.getToCard()).orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));
        //проверки
        checkSameCardOwner.check(fromCard, toCard);
        checkValidAmount.check(fromCard, toCard, transactionDto.getAmount());
        checkCardStatus.check(fromCard, toCard);
        //меняем деньги
        fromCard.setBalance(fromCard.getBalance().subtract(transactionDto.getAmount()));
        toCard.setBalance(toCard.getBalance().add(transactionDto.getAmount()));

        Transaction tx = new Transaction();
        tx.setFromCard(fromCard);
        tx.setToCard(toCard);
        tx.setAmount(transactionDto.getAmount());
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(tx);
        return transactionMapper.toDto(tx);
    }
}