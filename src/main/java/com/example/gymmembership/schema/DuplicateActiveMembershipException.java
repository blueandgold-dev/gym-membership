package com.example.gymmembership.schema;

public class DuplicateActiveMembershipException extends RuntimeException {
    public DuplicateActiveMembershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
