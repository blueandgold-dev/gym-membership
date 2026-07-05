package com.example.gymmembership.membership;

public enum MembershipStatus {
    PENDING,
    ACTIVE,
    SUSPENDED,
    EXPIRED,
    CANCELLED;

    public boolean canMoveTo(MembershipStatus next) {
        return switch (this) {
            case PENDING -> next == ACTIVE || next == CANCELLED;
            case ACTIVE -> next == SUSPENDED || next == EXPIRED || next == CANCELLED;
            case SUSPENDED -> next == ACTIVE || next == CANCELLED;
            case EXPIRED, CANCELLED -> false;
        };
    }
}
