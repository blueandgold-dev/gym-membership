package com.example.gymmembership.capstone.membership;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EnrollMemberRequest(
        @NotNull Long memberId,
        @NotNull Long planId,
        @NotNull @FutureOrPresent LocalDate startDate
) {
}
