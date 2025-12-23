package com.example.bankcards.exception;

public class NonUniqueDataException extends RuntimeException {
    public NonUniqueDataException(String message) {
        super(message);
    }
}
