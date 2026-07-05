package com.example.gymmembership.capstone.dashboard;

import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.payment.PaymentStatus;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Repository
public class CapstoneDashboardRepository {

    private final EntityManager entityManager;

    public CapstoneDashboardRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public long countActiveMembers() {
        return entityManager.createQuery("""
                select count(distinct m.member.id)
                  from Membership m
                 where m.status = :status
                """, Long.class)
                .setParameter("status", MembershipStatus.ACTIVE)
                .getSingleResult();
    }

    public List<ExpiringMembershipRow> findExpiringMemberships(LocalDate today, LocalDate until, Pageable pageable) {
        return entityManager.createQuery("""
                select new com.example.gymmembership.capstone.dashboard.ExpiringMembershipRow(
                    m.id,
                    concat(member.firstName, ' ', member.lastName),
                    plan.name,
                    m.endDate
                )
                  from Membership m
                  join m.member member
                  join m.plan plan
                 where m.status = :status
                   and m.endDate between :today and :until
                 order by m.endDate asc,
                          m.id asc
                """, ExpiringMembershipRow.class)
                .setParameter("status", MembershipStatus.ACTIVE)
                .setParameter("today", today)
                .setParameter("until", until)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
    }

    public BigDecimal totalRevenue(Instant from, Instant to) {
        return entityManager.createQuery("""
                select coalesce(sum(p.amount.amount), 0)
                  from Payment p
                 where p.status = :status
                   and p.paidAt >= :from
                   and p.paidAt < :to
                """, BigDecimal.class)
                .setParameter("status", PaymentStatus.COMPLETED)
                .setParameter("from", from)
                .setParameter("to", to)
                .getSingleResult();
    }

    public List<PlanRevenueRow> rankPlans(Pageable pageable) {
        return entityManager.createQuery("""
                select new com.example.gymmembership.capstone.dashboard.PlanRevenueRow(
                    plan.id,
                    plan.name,
                    count(distinct m.id),
                    coalesce(sum(p.amount.amount), 0)
                )
                  from Membership m
                  join m.plan plan
                  left join m.payments p
                 where m.status = :membershipStatus
                   and (p is null or p.status = :paymentStatus)
                 group by plan.id,
                          plan.name
                 order by coalesce(sum(p.amount.amount), 0) desc
                """, PlanRevenueRow.class)
                .setParameter("membershipStatus", MembershipStatus.ACTIVE)
                .setParameter("paymentStatus", PaymentStatus.COMPLETED)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
    }
}
