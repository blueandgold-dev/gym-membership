package com.example.gymmembership.error;

public class DuplicateMemberEmailException extends RuntimeException {

    public DuplicateMemberEmailException(String email) {
        super("Email is already registered: " + email);
    }

    public DuplicateMemberEmailException(String email, Throwable cause) {
        super("Email is already registered: " + email, cause);
    }
}
