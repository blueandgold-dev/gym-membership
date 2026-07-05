package com.example.gymmembership.concurrency;

public class MembershipConflictException extends RuntimeException {

    public MembershipConflictException(String message) {
        super(message);
    }

    public MembershipConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
