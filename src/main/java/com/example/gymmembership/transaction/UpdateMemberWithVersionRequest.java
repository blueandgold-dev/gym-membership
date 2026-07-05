package com.example.gymmembership.transaction;

public record UpdateMemberWithVersionRequest(
        String firstName,
        String lastName,
        String email,
        Long version
) {
}
