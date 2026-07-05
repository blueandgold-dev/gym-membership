package com.example.gymmembership.architecture.service;

import com.example.gymmembership.architecture.event.MembershipRenewedEvent;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.shared.Money;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Currency;

@Service
public class MembershipCommandService {

    private final MembershipRepository membershipRepository;
    private final ApplicationEventPublisher eventPublisher;

    public MembershipCommandService(
            MembershipRepository membershipRepository,
            ApplicationEventPublisher eventPublisher) {

        this.membershipRepository = membershipRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void renewMembership(Long membershipId, RenewMembershipRequest request) {
        Membership membership = membershipRepository.findByIdForUpdate(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        Payment payment = new Payment(new Money(
                request.amount(),
                Currency.getInstance(request.currency())
        ));
        payment.complete();

        membership.addPayment(payment);
        membership.renewUntil(membership.getEndDate().plusMonths(1));

        eventPublisher.publishEvent(new MembershipRenewedEvent(
                membership.getId(),
                membership.getMember().getId(),
                membership.getEndDate(),
                Instant.now()
        ));
    }

    @Transactional
    public void cancelMembership(Long membershipId) {
        Membership membership = membershipRepository.findByIdForUpdate(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        membership.cancel();
    }
}
