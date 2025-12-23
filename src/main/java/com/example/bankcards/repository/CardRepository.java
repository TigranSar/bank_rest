package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.status.CardStatus;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {
    boolean existsByCardNumber(String paramString);

    Optional<Card> findByCardNumber(String paramString);

    Page<Card> findAllByOwnerEmailAndStatus(String paramString, CardStatus paramCardStatus, Pageable paramPageable);

    Page<Card> findAllByOwnerEmail(String paramString, Pageable paramPageable);
}