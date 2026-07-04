package com.example.gymmembership.member.projection;

import com.example.gymmembership.member.EmailAddress;

public interface MemberListView {

    Long getId();

    String getFirstName();

    String getLastName();

    EmailAddress getEmail();

    boolean isActive();
}
