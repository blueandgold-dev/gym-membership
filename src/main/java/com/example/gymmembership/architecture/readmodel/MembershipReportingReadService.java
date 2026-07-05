package com.example.gymmembership.architecture.readmodel;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipReportingReadService {

    private final MembershipRevenueViewRepository repository;

    public MembershipReportingReadService(MembershipRevenueViewRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MembershipRevenueViewRow> revenueRows(MembershipStatus status) {
        return repository.findRowsByStatus(status == null ? null : status.name());
    }
}
