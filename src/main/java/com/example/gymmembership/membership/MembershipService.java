package com.example.gymmembership.membership;

import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.error.MembershipPlanNotFoundException;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.dto.MembershipHistoryItem;
import com.example.gymmembership.membership.dto.MembershipResponse;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentStatus;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import com.example.gymmembership.shared.Money;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

@Service
public class MembershipService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;

    public MembershipService(
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            MembershipRepository membershipRepository) {

        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public MembershipResponse registerInPlan(
            Long memberId,
            Long planId,
            LocalDate startDate) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException(planId));

        if (!plan.isActive()) {
            throw new IllegalStateException("Membership plan is inactive");
        }

        LocalDate endDate = startDate
                .plusMonths(plan.getDurationMonths())
                .minusDays(1);

        if (membershipRepository.existsOverlappingActiveMembership(memberId, startDate, endDate)) {
            throw new IllegalStateException("Member already has an active membership in this period");
        }

        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);
        membership.activate();

        return toResponse(membershipRepository.save(membership));
    }

    @Transactional
    public MembershipResponse recordPayment(
            Long membershipId,
            BigDecimal amount,
            Currency currency) {

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        Payment payment = new Payment(new Money(amount, currency));
        payment.complete();
        membership.addPayment(payment);

        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public Slice<MembershipHistoryItem> getMembershipHistory(
            Long memberId,
            int page,
            int size) {

        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50)
        );

        return membershipRepository.findByMemberIdOrderByStartDateDesc(memberId, pageable)
                .map(MembershipService::toHistoryItem);
    }

    private static MembershipHistoryItem toHistoryItem(Membership membership) {
        return new MembershipHistoryItem(
                membership.getId(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus(),
                membership.getPlan().getName()
        );
    }

    private static MembershipResponse toResponse(Membership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getMember().getId(),
                membership.getPlan().getId(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }
}
