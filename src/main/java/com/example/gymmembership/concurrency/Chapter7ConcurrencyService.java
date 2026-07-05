package com.example.gymmembership.concurrency;

import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.error.MembershipPlanNotFoundException;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class Chapter7ConcurrencyService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;
    private final EntityManager entityManager;
    private final RetrySupport retrySupport = new RetrySupport();

    public Chapter7ConcurrencyService(
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            MembershipRepository membershipRepository,
            EntityManager entityManager) {

        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public void renewWithOptimisticLock(Long membershipId, LocalDate newEndDate) {
        try {
            Membership membership = requireMembership(membershipId);
            membership.renewUntil(newEndDate);
            entityManager.flush();
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new MembershipConflictException(
                    "Membership was updated by another transaction. Please reload and try again.",
                    ex
            );
        }
    }

    @Transactional(readOnly = true)
    public MembershipConflictView reloadCurrentMembership(Long membershipId) {
        Membership membership = requireMembership(membershipId);
        return new MembershipConflictView(
                membership.getId(),
                membership.getStatus(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getVersion()
        );
    }

    @Transactional
    public void renewWithPessimisticLock(Long membershipId, LocalDate newEndDate) {
        try {
            Membership membership = membershipRepository.findByIdForUpdate(membershipId)
                    .orElseThrow(() -> new MembershipNotFoundException(membershipId));
            membership.renewUntil(newEndDate);
        } catch (PessimisticLockingFailureException ex) {
            throw new MembershipLockedException(
                    "Membership is currently being updated. Please try again.",
                    ex
            );
        }
    }

    @Transactional
    public Membership createActiveMembership(Long memberId, Long planId, LocalDate startDate) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new MembershipPlanNotFoundException(planId));

        LocalDate endDate = startDate.plusMonths(plan.getDurationMonths()).minusDays(1);
        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);
        membership.activate();

        try {
            return membershipRepository.saveAndFlush(membership);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateActiveMembershipException(
                    "Member already has an active membership",
                    ex
            );
        }
    }

    @Transactional
    public void activateIfPending(Long membershipId) {
        int updated = membershipRepository.changeStatusIfCurrent(
                membershipId,
                MembershipStatus.PENDING,
                MembershipStatus.ACTIVE
        );

        if (updated == 0) {
            throw new MembershipConflictException(
                    "Only pending memberships can be activated"
            );
        }
    }

    @Transactional
    public void cancelIfAllowed(Long membershipId) {
        int updated = membershipRepository.cancelIfAllowed(
                membershipId,
                List.of(
                        MembershipStatus.PENDING,
                        MembershipStatus.ACTIVE,
                        MembershipStatus.SUSPENDED
                ),
                MembershipStatus.CANCELLED
        );

        if (updated == 0) {
            throw new MembershipConflictException(
                    "Membership status changed. Please reload and try again."
            );
        }
    }

    public void expireMembershipWithRetry(Long membershipId) {
        retrySupport.retryTransientDatabaseFailure(() -> {
            activateIfPending(membershipId);
            return null;
        });
    }

    public void runDeadlockSafeRenewal(Long membershipId, LocalDate newEndDate) {
        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                renewWithPessimisticLock(membershipId, newEndDate);
                return;
            } catch (DeadlockLoserDataAccessException ex) {
                if (attempt == maxAttempts) {
                    throw ex;
                }
                sleepBeforeRetry(attempt);
            }
        }
    }

    private Membership requireMembership(Long membershipId) {
        return membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
    }

    private void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(attempt * 200L);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Retry interrupted", ex);
        }
    }
}
