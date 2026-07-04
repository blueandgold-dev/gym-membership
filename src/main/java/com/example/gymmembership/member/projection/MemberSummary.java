package com.example.gymmembership.member.projection;

import com.example.gymmembership.member.EmailAddress;

public record MemberSummary(
        Long id,
        String fullName,
        EmailAddress email
) {
}
