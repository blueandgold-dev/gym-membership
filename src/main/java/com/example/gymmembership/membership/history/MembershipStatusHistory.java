package com.example.gymmembership.membership.history;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "membership_status_history")
public class MembershipStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "membership_status_history_seq")
    @SequenceGenerator(
            name = "membership_status_history_seq",
            sequenceName = "membership_status_history_sequence",
            allocationSize = 50
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private Membership membership;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", length = 30)
    private MembershipStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private MembershipStatus newStatus;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(name = "changed_by", nullable = false, length = 100)
    private String changedBy;

    protected MembershipStatusHistory() {
    }

    public MembershipStatusHistory(
            Membership membership,
            MembershipStatus oldStatus,
            MembershipStatus newStatus,
            String reason,
            String changedBy) {

        this.membership = membership;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.reason = reason;
        this.changedBy = changedBy;
        this.changedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Membership getMembership() { return membership; }
    public MembershipStatus getOldStatus() { return oldStatus; }
    public MembershipStatus getNewStatus() { return newStatus; }
    public String getReason() { return reason; }
    public Instant getChangedAt() { return changedAt; }
    public String getChangedBy() { return changedBy; }
}
