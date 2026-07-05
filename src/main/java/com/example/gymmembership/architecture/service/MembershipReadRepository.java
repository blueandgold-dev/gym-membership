package com.example.gymmembership.architecture.service;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MembershipReadRepository {

    Page<MembershipRow> findRowsByStatus(MembershipStatus status, Pageable pageable);
}
