package com.example.gymmembership.plan;

import com.example.gymmembership.shared.AuditableEntity;
import com.example.gymmembership.shared.Money;
import jakarta.persistence.*;

@Entity
@Table(name = "membership_plan")
public class MembershipPlan extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "membership_plan_seq")
    @SequenceGenerator(name = "membership_plan_seq", sequenceName = "membership_plan_sequence", allocationSize = 50)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "duration_months", nullable = false)
    private int durationMonths;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "price_amount", nullable = false, precision = 10, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency", nullable = false, length = 3))
    })
    private Money price;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected MembershipPlan() {
    }

    public MembershipPlan(String name, int durationMonths, Money price) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Plan name is required");
        if (durationMonths <= 0) throw new IllegalArgumentException("Duration must be greater than zero");
        this.name = name.trim();
        this.durationMonths = durationMonths;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getDurationMonths() { return durationMonths; }
    public Money getPrice() { return price; }
    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }
}
