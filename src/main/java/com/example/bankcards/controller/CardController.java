package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardCreateDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.dto.transaction.TransactionDto;
import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.service.card.CardService;
import com.example.bankcards.service.transaction.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/v1/cards"})
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<CardResponseDto> createCard(@Valid @RequestBody CardCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.createCard(dto));
    }


    @GetMapping
    public ResponseEntity<Page<CardResponseDto>> getMyCards(@RequestParam(required = false) CardStatus status, @PageableDefault(size = 10, sort = {"createdAt"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(cardService.getMyCards(status, pageable));
    }


    @PatchMapping({"/{id}/block"})
    public ResponseEntity<CardResponseDto> blockCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.blockCard(id));
    }


    @PatchMapping({"/{id}/activate"})
    public ResponseEntity<CardResponseDto> activateCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id));
    }


    @DeleteMapping({"/{id}"})
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }


    @PostMapping({"/transfer"})
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransactionDto transactionDto) {
        return ResponseEntity.ok(transactionService.transferMoney(transactionDto));
    }
}
