package com.example.gymmembership.member.dto;

import java.time.LocalDate;

public record MemberResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate birthDate,
        boolean active
) {
}
