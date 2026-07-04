package com.example.gymmembership.member.dto;

public record MemberListItem(
        Long id,
        String firstName,
        String lastName,
        String email
) {
}
