package com.example.gymmembership.payment.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "payment_request",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payment_request_key",
                        columnNames = "idempotency_key"
                )
        }
)
public class PaymentRequestRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_request_seq")
    @SequenceGenerator(name = "payment_request_seq", sequenceName = "payment_request_sequence", allocationSize = 50)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "payment_id")
    private Long paymentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentRequestStatus status = PaymentRequestStatus.STARTED;

    protected PaymentRequestRecord() {
    }

    private PaymentRequestRecord(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
        this.idempotencyKey = idempotencyKey.trim();
    }

    public static PaymentRequestRecord started(String idempotencyKey) {
        return new PaymentRequestRecord(idempotencyKey);
    }

    public void markCompleted(Long paymentId) {
        this.paymentId = paymentId;
        this.status = PaymentRequestStatus.COMPLETED;
    }

    public void markFailed() {
        this.status = PaymentRequestStatus.FAILED;
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Long getPaymentId() { return paymentId; }
    public PaymentRequestStatus getStatus() { return status; }
}
