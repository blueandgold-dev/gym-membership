package com.example.gymmembership.capstone.member;

import com.example.gymmembership.member.Member;

import java.time.Instant;

public record CapstoneMemberDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        Instant createdAt,
        String createdBy
) {
    public static CapstoneMemberDto from(Member member) {
        return new CapstoneMemberDto(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail().value(),
                member.getCreatedAt(),
                member.getCreatedBy()
        );
    }
}
