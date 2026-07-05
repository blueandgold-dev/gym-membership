package com.example.gymmembership.payment.idempotency;

import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.shared.Money;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;

@Service
public class IdempotentPaymentService {

    private final PaymentRequestRecordRepository paymentRequestRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final EntityManager entityManager;

    public IdempotentPaymentService(
            PaymentRequestRecordRepository paymentRequestRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            EntityManager entityManager) {

        this.paymentRequestRepository = paymentRequestRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public PaymentReceipt recordPayment(
            Long membershipId,
            BigDecimal amount,
            Currency currency,
            String idempotencyKey) {

        return paymentRequestRepository.findByIdempotencyKey(idempotencyKey)
                .map(this::receiptFor)
                .orElseGet(() -> processFirstRequest(
                        membershipId,
                        amount,
                        currency,
                        idempotencyKey
                ));
    }

    private PaymentReceipt processFirstRequest(
            Long membershipId,
            BigDecimal amount,
            Currency currency,
            String idempotencyKey) {

        PaymentRequestRecord requestRecord = PaymentRequestRecord.started(idempotencyKey);

        try {
            paymentRequestRepository.saveAndFlush(requestRecord);
        } catch (DataIntegrityViolationException ex) {
            return paymentRequestRepository.findByIdempotencyKey(idempotencyKey)
                    .map(this::receiptFor)
                    .orElseThrow(() -> ex);
        }

        Membership membership = membershipRepository.findByIdForUpdate(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        Payment payment = new Payment(new Money(amount, currency));
        payment.complete();
        membership.addPayment(payment);

        entityManager.flush();
        requestRecord.markCompleted(payment.getId());

        return toReceipt(payment);
    }

    private PaymentReceipt receiptFor(PaymentRequestRecord requestRecord) {
        Payment payment = paymentRepository.findById(requestRecord.getPaymentId())
                .orElseThrow(() -> new IllegalStateException("Payment request has no completed payment"));

        return toReceipt(payment);
    }

    private PaymentReceipt toReceipt(Payment payment) {
        return new PaymentReceipt(
                payment.getId(),
                payment.getMembership().getId(),
                payment.getAmount().getAmount(),
                payment.getAmount().getCurrency().getCurrencyCode()
        );
    }
}
