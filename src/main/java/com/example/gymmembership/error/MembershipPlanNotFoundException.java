package com.example.gymmembership.error;

public class MembershipPlanNotFoundException extends RuntimeException {

    public MembershipPlanNotFoundException(Long planId) {
        super("Membership plan not found: " + planId);
    }
}
