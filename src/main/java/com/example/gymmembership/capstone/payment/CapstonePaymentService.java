package com.example.gymmembership.capstone.payment;

import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.history.MembershipStatusHistory;
import com.example.gymmembership.membership.history.MembershipStatusHistoryRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.shared.Money;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Currency;

@Service
public class CapstonePaymentService {

    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;
    private final EntityManager entityManager;

    public CapstonePaymentService(
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            MembershipStatusHistoryRepository statusHistoryRepository,
            EntityManager entityManager) {
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CapstonePaymentDto recordInitialPayment(RecordInitialPaymentRequest request) {
        var existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            return CapstonePaymentDto.from(existing.get());
        }

        Membership membership = membershipRepository.findByIdForUpdate(request.membershipId())
                .orElseThrow(() -> new MembershipNotFoundException(request.membershipId()));
        MembershipStatus oldStatus = membership.getStatus();

        Payment payment = Payment.completed(
                request.idempotencyKey(),
                new Money(request.amount(), Currency.getInstance(request.currency())),
                Instant.now()
        );

        try {
            membership.recordInitialPayment(payment);
            if (oldStatus != membership.getStatus()) {
                statusHistoryRepository.save(new MembershipStatusHistory(membership, oldStatus, membership.getStatus(), "Initial payment recorded", "system"));
            }
            entityManager.flush();
            return CapstonePaymentDto.from(payment);
        } catch (DataIntegrityViolationException ex) {
            Payment duplicate = paymentRepository.findByIdempotencyKey(request.idempotencyKey()).orElseThrow();
            return CapstonePaymentDto.from(duplicate);
        }
    }
}
