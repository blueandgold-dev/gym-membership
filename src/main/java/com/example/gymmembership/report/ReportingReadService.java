package com.example.gymmembership.report;

import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.payment.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReportingReadService {

    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final MembershipReportRepository membershipReportRepository;

    public ReportingReadService(
            MemberRepository memberRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            MembershipReportRepository membershipReportRepository) {
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.membershipReportRepository = membershipReportRepository;
    }

    @Transactional(readOnly = true)
    public DashboardReadModel dashboard() {
        LocalDate today = LocalDate.now();
        return new DashboardReadModel(
                memberRepository.countByActiveTrue(),
                membershipRepository.countByStatus(MembershipStatus.ACTIVE),
                membershipRepository.countByEndDateBetweenAndStatus(
                        today,
                        today.plusDays(7),
                        MembershipStatus.ACTIVE
                ),
                paymentRepository.sumPaymentsByStatus(PaymentStatus.COMPLETED)
        );
    }

    @Transactional(readOnly = true)
    public Page<MembershipSummaryReadModel> activeMemberships(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                Math.min(size, 100),
                Sort.by("startDate").descending().and(Sort.by("id").descending())
        );
        return membershipReportRepository.findByStatus(MembershipStatus.ACTIVE, pageable);
    }

    @Transactional(readOnly = true)
    public List<MembershipSummaryReadModel> memberHistory(Long memberId) {
        return membershipReportRepository.findByMemberId(memberId);
    }
}
