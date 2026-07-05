package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.capstone.event.MembershipReactivatedEvent;
import com.example.gymmembership.capstone.event.MembershipRenewedEvent;
import com.example.gymmembership.capstone.event.MembershipSuspendedEvent;
import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.error.MembershipPlanNotFoundException;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.history.MembershipStatusHistory;
import com.example.gymmembership.membership.history.MembershipStatusHistoryRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import com.example.gymmembership.shared.Money;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;

@Service
public class CapstoneMembershipService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;
    private final CapstoneMembershipSearchRepository searchRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CapstoneMembershipService(
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            MembershipStatusHistoryRepository statusHistoryRepository,
            CapstoneMembershipSearchRepository searchRepository,
            ApplicationEventPublisher eventPublisher) {
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.searchRepository = searchRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CapstoneMembershipDto enroll(EnrollMemberRequest request) {
        Member member = memberRepository.findByIdAndDeletedFalse(request.memberId())
                .orElseThrow(() -> new MemberNotFoundException(request.memberId()));
        MembershipPlan plan = planRepository.findByIdAndActiveTrue(request.planId())
                .orElseThrow(() -> new MembershipPlanNotFoundException(request.planId()));

        LocalDate endDate = request.startDate().plusMonths(plan.getDurationMonths()).minusDays(1);
        if (membershipRepository.existsOverlappingActiveMembership(member.getId(), request.startDate(), endDate)) {
            throw new IllegalStateException("Member already has an active or pending membership for this period.");
        }

        Membership membership = Membership.enroll(member, plan, request.startDate(), endDate);
        membershipRepository.save(membership);
        statusHistoryRepository.save(new MembershipStatusHistory(membership, null, membership.getStatus(), "Membership enrolled", "system"));
        return CapstoneMembershipDto.from(membership);
    }

    @Transactional(readOnly = true)
    public Page<CapstoneMembershipRow> search(CapstoneMembershipSearchCriteria criteria, Pageable pageable) {
        return searchRepository.search(criteria, pageable);
    }

    @Transactional
    public CapstoneMembershipDto renew(Long membershipId, RenewMembershipRequest request) {
        if (!membershipId.equals(request.membershipId())) {
            throw new IllegalArgumentException("Membership ID does not match request body.");
        }

        var existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            return CapstoneMembershipDto.from(existing.get().getMembership());
        }

        Membership membership = membershipRepository.findByIdForRenewal(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        MembershipStatus oldStatus = membership.getStatus();

        Payment payment = Payment.completed(
                request.idempotencyKey(),
                new Money(request.amount(), Currency.getInstance(request.currency())),
                Instant.now()
        );

        membership.addPayment(payment);
        membership.renew(LocalDate.now());
        statusHistoryRepository.save(new MembershipStatusHistory(membership, oldStatus, membership.getStatus(), "Membership renewed", "system"));

        eventPublisher.publishEvent(new MembershipRenewedEvent(
                membership.getId(),
                membership.getMemberId(),
                membership.getEndDate(),
                Instant.now()
        ));

        return CapstoneMembershipDto.from(membership);
    }

    @Transactional
    public CapstoneMembershipDto suspend(Long membershipId, SuspendMembershipRequest request) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        MembershipStatus oldStatus = membership.getStatus();
        membership.suspend();
        statusHistoryRepository.save(new MembershipStatusHistory(membership, oldStatus, membership.getStatus(), request.reason(), "system"));
        eventPublisher.publishEvent(new MembershipSuspendedEvent(membership.getId(), membership.getMemberId(), request.reason(), Instant.now()));
        return CapstoneMembershipDto.from(membership);
    }

    @Transactional
    public CapstoneMembershipDto reactivate(Long membershipId, ReactivateMembershipRequest request) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        MembershipStatus oldStatus = membership.getStatus();
        membership.reactivate();
        statusHistoryRepository.save(new MembershipStatusHistory(membership, oldStatus, membership.getStatus(), request.note(), "system"));
        eventPublisher.publishEvent(new MembershipReactivatedEvent(membership.getId(), membership.getMemberId(), Instant.now()));
        return CapstoneMembershipDto.from(membership);
    }
}
