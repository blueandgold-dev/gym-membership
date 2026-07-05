package com.example.gymmembership.performance;

import java.time.LocalDate;

public record MembershipCursor(
        LocalDate startDate,
        Long id
) {
}
