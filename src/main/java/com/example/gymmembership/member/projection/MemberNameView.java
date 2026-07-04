package com.example.gymmembership.member.projection;

import org.springframework.beans.factory.annotation.Value;

public interface MemberNameView {

    Long getId();

    String getFirstName();

    String getLastName();

    @Value("#{target.firstName + ' ' + target.lastName}")
    String getFullName();
}
