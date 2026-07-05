package com.example.gymmembership.payment;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.payment.metadata.PaymentMetadata;
import com.example.gymmembership.shared.AuditableEntity;
import com.example.gymmembership.shared.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@NamedQuery(
        name = "Payment.findCompletedByMembership",
        query = """
                select p
                  from Payment p
                 where p.membership.id = :membershipId
                   and p.status = :status
                 order by p.paidAt desc,
                          p.id desc
                """
)
@Table(name = "payment")
public class Payment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @SequenceGenerator(name = "payment_seq", sequenceName = "payment_sequence", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private Membership membership;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "amount", nullable = false, precision = 10, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private Money amount;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "idempotency_key", length = 100, unique = true)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private PaymentMetadata metadata;

    protected Payment() {
    }

    public Payment(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Payment amount is required");
        }
        this.amount = amount;
    }

    public static Payment completed(String idempotencyKey, Money amount, Instant paidAt) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
        Payment payment = new Payment(amount);
        payment.idempotencyKey = idempotencyKey.trim();
        payment.status = PaymentStatus.COMPLETED;
        payment.paidAt = paidAt == null ? Instant.now() : paidAt;
        return payment;
    }

    public void assignMembership(Membership membership) {
        if (membership == null) {
            throw new IllegalArgumentException("Membership is required");
        }
        this.membership = membership;
    }

    public void complete() {
        status = PaymentStatus.COMPLETED;
        paidAt = Instant.now();
    }

    public void changeMetadata(PaymentMetadata metadata) {
        this.metadata = metadata;
    }

    public Long getId() { return id; }
    public Membership getMembership() { return membership; }
    public Money getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public Instant getPaidAt() { return paidAt; }
    public PaymentMetadata getMetadata() { return metadata; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public boolean isCompleted() { return status == PaymentStatus.COMPLETED; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Payment payment)) return false;
        return id != null && id.equals(payment.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
