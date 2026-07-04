package com.example.gymmembership.report;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public class CriteriaMembershipReportService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<Membership> findActiveMemberships() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Membership> query = cb.createQuery(Membership.class);
        Root<Membership> membership = query.from(Membership.class);

        Predicate active = cb.equal(membership.get("status"), MembershipStatus.ACTIVE);
        Predicate notExpired = cb.greaterThanOrEqualTo(membership.get("endDate"), LocalDate.now());

        query.select(membership)
                .where(cb.and(active, notExpired))
                .orderBy(cb.desc(membership.get("startDate")), cb.desc(membership.get("id")));

        return entityManager.createQuery(query).getResultList();
    }

    @Transactional(readOnly = true)
    public List<Tuple> findMembershipPaymentTuples() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<Membership> membership = query.from(Membership.class);
        Join<Membership, Payment> payment = membership.join("payments");

        query.multiselect(
                membership.get("id").alias("membershipId"),
                membership.get("startDate").alias("startDate"),
                membership.get("endDate").alias("endDate"),
                cb.count(payment).alias("paymentCount"),
                cb.sum(payment.get("amount").get("amount")).alias("totalPaid")
        );
        query.where(cb.equal(payment.get("status"), PaymentStatus.COMPLETED));
        query.groupBy(membership.get("id"), membership.get("startDate"), membership.get("endDate"));
        query.orderBy(cb.desc(cb.sum(payment.get("amount").get("amount"))), cb.asc(membership.get("id")));

        return entityManager.createQuery(query).getResultList();
    }

    @Transactional(readOnly = true)
    public List<MembershipPaymentSummary> findMembershipPaymentSummaries() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MembershipPaymentSummary> query = cb.createQuery(MembershipPaymentSummary.class);
        Root<Membership> membership = query.from(Membership.class);
        Join<Membership, Payment> payment = membership.join("payments");

        query.select(cb.construct(
                MembershipPaymentSummary.class,
                membership.get("id"),
                membership.get("startDate"),
                membership.get("endDate"),
                cb.count(payment),
                cb.coalesce(cb.sum(payment.get("amount").get("amount")), BigDecimal.ZERO)
        ));
        query.where(cb.equal(payment.get("status"), PaymentStatus.COMPLETED));
        query.groupBy(membership.get("id"), membership.get("startDate"), membership.get("endDate"));

        TypedQuery<MembershipPaymentSummary> typedQuery = entityManager.createQuery(query);
        return typedQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<PlanRevenueReport> findPlanRevenueWithSqlResultSetMapping() {
        String sql = """
                select
                    plan.id as plan_id,
                    plan.name as plan_name,
                    count(distinct membership.id) as membership_count,
                    coalesce(sum(payment.amount), 0) as total_revenue
                from membership_plan plan
                left join membership
                  on membership.plan_id = plan.id
                left join payment
                  on payment.membership_id = membership.id
                 and payment.status = 'COMPLETED'
                group by plan.id,
                         plan.name
                order by total_revenue desc
                """;

        return entityManager
                .createNativeQuery(sql, "PlanRevenueReportMapping")
                .getResultList();
    }
}
