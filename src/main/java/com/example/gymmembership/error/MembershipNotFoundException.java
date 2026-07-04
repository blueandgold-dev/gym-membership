package com.example.gymmembership.error;

public class MembershipNotFoundException extends RuntimeException {

    public MembershipNotFoundException(Long membershipId) {
        super("Membership not found: " + membershipId);
    }
}
