package com.example.gymmembership.dashboard;

import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.payment.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;

    public DashboardService(
            MemberRepository memberRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository) {

        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardMetrics getDashboardMetrics() {
        return new DashboardMetrics(
                memberRepository.count(),
                memberRepository.countByActiveTrue(),
                membershipRepository.countByStatus(MembershipStatus.ACTIVE),
                membershipRepository.countByStatus(MembershipStatus.PENDING),
                paymentRepository.countByStatus(PaymentStatus.COMPLETED)
        );
    }
}
