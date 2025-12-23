package com.example.bankcards.exception;

public class NotSameCardOwnerException extends RuntimeException {
    public NotSameCardOwnerException(String message) {
        super(message);
    }

}
