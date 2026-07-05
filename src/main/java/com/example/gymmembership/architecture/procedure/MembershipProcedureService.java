package com.example.gymmembership.architecture.procedure;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipProcedureService {

    private final MembershipProcedureRepository procedureRepository;

    public MembershipProcedureService(MembershipProcedureRepository procedureRepository) {
        this.procedureRepository = procedureRepository;
    }

    @Transactional(readOnly = true)
    public MembershipSummaryDto calculateMemberSummary(Long memberId) {
        return procedureRepository.calculateMemberSummary(memberId);
    }

    @Transactional(readOnly = true)
    public List<MembershipRevenueRow> membershipRevenueReport() {
        return procedureRepository.membershipRevenueReport();
    }
}
