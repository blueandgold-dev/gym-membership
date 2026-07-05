package com.example.gymmembership.schema;

public class InvalidPaymentAmountException extends RuntimeException {
    public InvalidPaymentAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}
