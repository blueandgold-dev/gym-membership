package com.example.gymmembership.membership.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RegisterMembershipRequest(
        @NotNull Long memberId,
        @NotNull Long planId,
        @NotNull LocalDate startDate
) {
}
