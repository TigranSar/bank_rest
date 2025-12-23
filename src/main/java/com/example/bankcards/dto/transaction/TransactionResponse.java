package com.example.bankcards.dto.transaction;

import com.example.bankcards.entity.status.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private TransactionStatus status;
    private LocalDateTime createdAt;
}