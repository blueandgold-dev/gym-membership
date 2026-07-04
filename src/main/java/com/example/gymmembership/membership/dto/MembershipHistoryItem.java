package com.example.gymmembership.membership.dto;

import com.example.gymmembership.membership.MembershipStatus;
import java.time.LocalDate;

public record MembershipHistoryItem(
        Long id,
        LocalDate startDate,
        LocalDate endDate,
        MembershipStatus status,
        String planName
) {
}
