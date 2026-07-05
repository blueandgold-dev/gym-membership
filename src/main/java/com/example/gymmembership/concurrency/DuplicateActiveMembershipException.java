package com.example.gymmembership.concurrency;

public class DuplicateActiveMembershipException extends RuntimeException {

    public DuplicateActiveMembershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
