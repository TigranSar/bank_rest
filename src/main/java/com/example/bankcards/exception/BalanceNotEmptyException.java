package com.example.bankcards.exception;

public class BalanceNotEmptyException extends RuntimeException {
    public BalanceNotEmptyException(String message) {
        super(message);
    }
}