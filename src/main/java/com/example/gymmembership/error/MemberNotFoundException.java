package com.example.gymmembership.error;

public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(Long memberId) {
        super("Member not found: " + memberId);
    }

    public MemberNotFoundException(String email) {
        super("Member not found: " + email);
    }
}
