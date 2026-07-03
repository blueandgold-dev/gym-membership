package com.example.gymmembership.member;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MemberEqualityTest {

    @Test
    void newMembersAreNotEqual() {
        Member first = new Member("Anna", "Santos", new EmailAddress("anna@example.com"), LocalDate.of(1995, 8, 21));
        Member second = new Member("Anna", "Santos", new EmailAddress("anna@example.com"), LocalDate.of(1995, 8, 21));
        assertThat(first).isNotEqualTo(second);
    }
}
