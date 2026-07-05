package com.example.gymmembership.schema;

public class DuplicateMembershipPeriodException extends RuntimeException {
    public DuplicateMembershipPeriodException(String message, Throwable cause) {
        super(message, cause);
    }
}
