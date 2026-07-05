package com.example.gymmembership.architecture.procedure;

import java.math.BigDecimal;

public record MembershipSummaryDto(
        Integer activeCount,
        BigDecimal totalPaid
) {
}
