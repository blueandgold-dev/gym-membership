package com.example.gymmembership.payment;

import com.example.gymmembership.shared.AuditableEntity;
import com.example.gymmembership.shared.Money;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "payment")
public class Payment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @SequenceGenerator(name = "payment_seq", sequenceName = "payment_sequence", allocationSize = 50)
    private Long id;

    @Column(name = "membership_id", nullable = false)
    private Long membershipId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "amount", nullable = false, precision = 10, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private Money amount;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    protected Payment() {
    }

    public Payment(Long membershipId, Money amount) {
        this.membershipId = membershipId;
        this.amount = amount;
    }

    public void complete() {
        status = PaymentStatus.COMPLETED;
        paidAt = Instant.now();
    }

    public Long getId() { return id; }
    public PaymentStatus getStatus() { return status; }
    public Instant getPaidAt() { return paidAt; }
}
