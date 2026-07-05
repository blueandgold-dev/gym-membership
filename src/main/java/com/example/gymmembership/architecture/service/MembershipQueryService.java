package com.example.gymmembership.architecture.service;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipQueryService {

    private final MembershipReadRepository membershipReadRepository;

    public MembershipQueryService(MembershipReadRepository membershipReadRepository) {
        this.membershipReadRepository = membershipReadRepository;
    }

    @Transactional(readOnly = true)
    public Page<MembershipRow> findRowsByStatus(MembershipStatus status, Pageable pageable) {
        return membershipReadRepository.findRowsByStatus(status, pageable);
    }
}
