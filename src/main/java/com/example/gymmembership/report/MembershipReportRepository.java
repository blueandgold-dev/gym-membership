package com.example.gymmembership.report;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface MembershipReportRepository extends Repository<MembershipSummaryReadModel, Long> {

    Optional<MembershipSummaryReadModel> findById(Long id);

    Page<MembershipSummaryReadModel> findByStatus(MembershipStatus status, Pageable pageable);

    List<MembershipSummaryReadModel> findByMemberId(Long memberId);

    List<MembershipSummaryReadModel> findByPlanId(Long planId);
}
