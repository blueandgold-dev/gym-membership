package com.example.gymmembership.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Audited
@NamedEntityGraph(
        name = "Membership.withMemberAndPlan",
        attributeNodes = {
                @NamedAttributeNode("member"),
                @NamedAttributeNode("plan")
        }
)
@NamedEntityGraph(
        name = "Membership.withMemberPlanAndPayments",
        attributeNodes = {
                @NamedAttributeNode("member"),
                @NamedAttributeNode("plan"),
                @NamedAttributeNode("payments")
        }
)
@NamedQueries({
        @NamedQuery(
                name = "Membership.findActiveByMember",
                query = """
                        select m
                          from Membership m
                         where m.member.id = :memberId
                           and m.status = :status
                         order by m.startDate desc,
                                  m.id desc
                        """
        ),
        @NamedQuery(
                name = "Membership.findMembershipHistoryNamed",
                query = """
                        select m
                          from Membership m
                         where m.member.id = :memberId
                         order by m.startDate desc,
                                  m.id desc
                        """
        )
})
@Table(name = "membership")
public class Membership extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "membership_seq")
    @SequenceGenerator(name = "membership_seq", sequenceName = "membership_sequence", allocationSize = 50)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @BatchSize(size = 20)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @BatchSize(size = 20)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MembershipStatus status = MembershipStatus.PENDING;

    @NotAudited
    @OneToMany(
            mappedBy = "membership",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    @BatchSize(size = 20)
    @OrderBy("paidAt DESC")
    private List<Payment> payments = new ArrayList<>();

    protected Membership() {
    }

    public Membership(MembershipPlan plan, LocalDate startDate, LocalDate endDate) {
        if (plan == null) {
            throw new IllegalArgumentException("Membership plan is required");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Membership dates are invalid");
        }
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static Membership enroll(Member member, MembershipPlan plan, LocalDate startDate, LocalDate endDate) {
        Membership membership = new Membership(plan, startDate, endDate);
        membership.assignMember(member);
        membership.status = MembershipStatus.PENDING;
        return membership;
    }

    public void assignMember(Member member) {
        this.member = member;
    }

    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment is required");
        }
        payments.add(payment);
        payment.assignMembership(this);
    }

    public void recordInitialPayment(Payment payment) {
        if (status == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("Cannot record payment for a cancelled membership");
        }
        addPayment(payment);
        if (payment.isCompleted()) {
            if (status == MembershipStatus.PENDING) {
                changeStatusTo(MembershipStatus.ACTIVE);
            }
        }
    }

    public void renew(LocalDate renewalDate) {
        if (status == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled memberships cannot be renewed");
        }
        LocalDate effectiveDate = renewalDate == null ? LocalDate.now() : renewalDate;
        LocalDate baseDate = endDate.isBefore(effectiveDate) ? effectiveDate : endDate.plusDays(1);
        endDate = baseDate.plusMonths(plan.getDurationMonths()).minusDays(1);
        status = MembershipStatus.ACTIVE;
    }

    public void reactivate() {
        if (status != MembershipStatus.SUSPENDED) {
            throw new IllegalStateException("Only a suspended membership can be reactivated");
        }
        if (endDate.isBefore(LocalDate.now())) {
            throw new IllegalStateException("Expired memberships cannot be reactivated");
        }
        changeStatusTo(MembershipStatus.ACTIVE);
    }

    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        return !otherEnd.isBefore(startDate) && !otherStart.isAfter(endDate);
    }

    public void activate() {
        changeStatusTo(MembershipStatus.ACTIVE);
    }

    public void changeStatusTo(MembershipStatus nextStatus) {
        if (!status.canMoveTo(nextStatus)) {
            throw new IllegalStateException("Invalid membership status transition");
        }
        status = nextStatus;
    }

    public void renewUntil(LocalDate newEndDate) {
        if (newEndDate == null) {
            throw new IllegalArgumentException("New end date is required");
        }
        if (newEndDate.isBefore(endDate)) {
            throw new IllegalArgumentException("New end date must not be before the current end date");
        }
        endDate = newEndDate;
        if (status != MembershipStatus.ACTIVE) {
            changeStatusTo(MembershipStatus.ACTIVE);
        }
    }

    public void suspend() {
        if (status != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Only an active membership can be suspended");
        }
        changeStatusTo(MembershipStatus.SUSPENDED);
    }

    public void cancel() {
        changeStatusTo(MembershipStatus.CANCELLED);
    }

    public Long getId() { return id; }
    public Long getMemberId() { return member == null ? null : member.getId(); }
    public Long getPlanId() { return plan == null ? null : plan.getId(); }
    public Long getVersion() { return version; }
    public Member getMember() { return member; }
    public MembershipPlan getPlan() { return plan; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public MembershipStatus getStatus() { return status; }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Membership membership)) return false;
        return id != null && id.equals(membership.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
