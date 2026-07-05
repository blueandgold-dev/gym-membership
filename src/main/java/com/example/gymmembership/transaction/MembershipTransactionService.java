package com.example.gymmembership.transaction;

import com.example.gymmembership.audit.AuditService;
import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.error.MembershipPlanNotFoundException;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.outbox.OutboxEvent;
import com.example.gymmembership.outbox.OutboxEventRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import com.example.gymmembership.shared.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

@Service
public class MembershipTransactionService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;
    private final AuditService auditService;
    private final OutboxEventRepository outboxEventRepository;

    public MembershipTransactionService(
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            MembershipRepository membershipRepository,
            AuditService auditService,
            OutboxEventRepository outboxEventRepository) {

        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.auditService = auditService;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional
    public Membership persistNewMembership(Long memberId, Long planId, LocalDate startDate) {
        Member member = requireMember(memberId);
        MembershipPlan plan = requirePlan(planId);
        LocalDate endDate = calculateEndDate(startDate, plan);
        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);
        return membershipRepository.save(membership);
    }

    @Transactional(rollbackFor = PaymentGatewayException.class)
    public Membership registerWithInitialPayment(
            Long memberId,
            Long planId,
            LocalDate startDate,
            BigDecimal amount,
            Currency currency) throws PaymentGatewayException {

        Member member = requireMember(memberId);
        MembershipPlan plan = requirePlan(planId);
        validatePlanAvailable(plan);

        LocalDate endDate = calculateEndDate(startDate, plan);
        validateNoOverlappingActiveMembership(memberId, startDate, endDate);
        validatePaymentAmount(amount);

        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);

        Payment payment = new Payment(new Money(amount, currency));
        payment.complete();
        membership.addPayment(payment);
        membership.activate();

        Membership saved = membershipRepository.save(membership);
        outboxEventRepository.save(new OutboxEvent(
                "MembershipRegistered",
                "{\"membershipId\":" + saved.getId() + ",\"memberId\":" + member.getId() + "}"
        ));
        return saved;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Membership registerWithoutOverlapStrictly(
            Long memberId,
            Long planId,
            LocalDate startDate) {

        Member member = requireMember(memberId);
        MembershipPlan plan = requirePlan(planId);
        validatePlanAvailable(plan);

        LocalDate endDate = calculateEndDate(startDate, plan);
        validateNoOverlappingActiveMembership(memberId, startDate, endDate);

        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);
        membership.activate();
        return membershipRepository.save(membership);
    }

    @Transactional
    public void renewMembership(
            Long membershipId,
            BigDecimal amount,
            Currency currency,
            LocalDate today) {

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        if (membership.getStatus() == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled memberships cannot be renewed");
        }

        MembershipPlan plan = membership.getPlan();
        validatePlanAvailable(plan);
        validatePaymentAmount(amount);

        LocalDate baseDate = membership.getEndDate().isBefore(today)
                ? today
                : membership.getEndDate();
        LocalDate newEndDate = baseDate.plusMonths(plan.getDurationMonths());

        Payment payment = new Payment(new Money(amount, currency));
        payment.complete();
        membership.addPayment(payment);
        membership.renewUntil(newEndDate);
    }

    @Transactional
    public void registerAndAudit(Long memberId, Long planId, LocalDate startDate) {
        Membership membership = persistNewMembership(memberId, planId, startDate);
        auditService.recordAudit("Membership created: " + membership.getId());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void addInitialPaymentInsideExistingTransaction(
            Membership membership,
            BigDecimal amount,
            Currency currency) {

        validatePaymentAmount(amount);
        Payment payment = new Payment(new Money(amount, currency));
        payment.complete();
        membership.addPayment(payment);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String buildLargeReportOutsideTransaction() {
        return "Large report should be generated without holding a write transaction.";
    }

    @Transactional(propagation = Propagation.NEVER)
    public void callExternalPaymentGatewayOutsideTransaction() {
        // External calls should not run inside a database transaction.
    }

    @Transactional(propagation = Propagation.NESTED)
    public void importOneMembershipWithSavepoint(Long memberId, Long planId, LocalDate startDate) {
        persistNewMembership(memberId, planId, startDate);
    }

    private Member requireMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    private MembershipPlan requirePlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException(planId));
    }

    private static LocalDate calculateEndDate(LocalDate startDate, MembershipPlan plan) {
        return startDate.plusMonths(plan.getDurationMonths()).minusDays(1);
    }

    private void validateNoOverlappingActiveMembership(Long memberId, LocalDate startDate, LocalDate endDate) {
        if (membershipRepository.existsOverlappingActiveMembership(memberId, startDate, endDate)) {
            throw new IllegalStateException("Member already has an active membership in this period");
        }
    }

    private static void validatePlanAvailable(MembershipPlan plan) {
        if (!plan.isActive()) {
            throw new IllegalStateException("Membership plan is not available");
        }
    }

    private static void validatePaymentAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
    }

    public static void chargeExternalGateway(BigDecimal amount) throws PaymentGatewayException {
        if (amount == null || amount.signum() <= 0) {
            throw new PaymentGatewayException("Payment gateway rejected the amount");
        }
    }
}
