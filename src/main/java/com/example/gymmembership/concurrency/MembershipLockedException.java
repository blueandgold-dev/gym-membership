package com.example.gymmembership.concurrency;

public class MembershipLockedException extends RuntimeException {

    public MembershipLockedException(String message, Throwable cause) {
        super(message, cause);
    }
}
