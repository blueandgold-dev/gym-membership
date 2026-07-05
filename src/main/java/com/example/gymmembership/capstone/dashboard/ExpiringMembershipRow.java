package com.example.gymmembership.capstone.dashboard;

import java.time.LocalDate;

public record ExpiringMembershipRow(
        Long membershipId,
        String memberName,
        String planName,
        LocalDate endDate
) {
}
