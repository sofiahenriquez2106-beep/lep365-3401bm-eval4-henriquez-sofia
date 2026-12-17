package com.example.biblioteca.error;

public class ConflictoException extends RuntimeException {
    public ConflictoException(String message) {
        super(message);
    }
}