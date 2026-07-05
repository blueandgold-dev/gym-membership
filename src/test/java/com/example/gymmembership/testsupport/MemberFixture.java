package com.example.gymmembership.testsupport;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;

public class MemberFixture {

    private String firstName = "Ana";
    private String lastName = "Santos";
    private String email = "ana@example.com";

    public static MemberFixture aMember() {
        return new MemberFixture();
    }

    public MemberFixture named(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        return this;
    }

    public MemberFixture withEmail(String email) {
        this.email = email;
        return this;
    }

    public Member build() {
        return new Member(firstName, lastName, new EmailAddress(email), null);
    }
}
