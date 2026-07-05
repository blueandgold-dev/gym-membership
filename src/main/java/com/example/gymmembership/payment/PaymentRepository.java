package com.example.gymmembership.payment;

import com.example.gymmembership.payment.projection.DashboardPaymentSummary;
import com.example.gymmembership.payment.projection.MemberPaymentSummary;
import com.example.gymmembership.payment.projection.MemberPaymentSummaryView;
import com.example.gymmembership.payment.projection.PaymentSummary;
import com.example.gymmembership.payment.projection.PaymentTotalView;
import com.example.gymmembership.payment.projection.PlanRevenueSummary;
import com.example.gymmembership.payment.projection.PlanRevenueSummaryView;
import com.example.gymmembership.payment.projection.RecentPaymentView;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    long countByStatus(PaymentStatus status);

    long countByMembershipIdAndStatus(Long membershipId, PaymentStatus status);

    List<Payment> findByMembershipId(Long membershipId);

    List<Payment> findByMembershipMemberId(Long memberId);

    List<Payment> findByPaidAtIsNull();

    List<Payment> findByPaidAtIsNotNull();

    List<Payment> findByStatusAndPaidAtIsNull(PaymentStatus status);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    Optional<Payment> findFirstByMembershipIdOrderByPaidAtDesc(Long membershipId);

    Optional<Payment> findTopByMembershipIdOrderByPaidAtDesc(Long membershipId);

    List<Payment> findTop5ByStatusOrderByPaidAtDesc(PaymentStatus status);

    List<RecentPaymentView> findTop10ByStatusOrderByPaidAtDesc(PaymentStatus status);

    List<Payment> findByStatus(PaymentStatus status, Sort sort);

    @Query("""
            select coalesce(sum(p.amount.amount), 0)
              from Payment p
             where p.status = :status
            """)
    BigDecimal sumPaymentsByStatus(@Param("status") PaymentStatus status);

    @Query("""
            select coalesce(avg(p.amount.amount), 0)
              from Payment p
             where p.status = :status
            """)
    BigDecimal averagePaymentAmount(@Param("status") PaymentStatus status);

    @Query("""
            select new com.example.gymmembership.payment.projection.PaymentSummary(
                count(p),
                coalesce(sum(p.amount.amount), 0),
                coalesce(avg(p.amount.amount), 0)
            )
              from Payment p
             where p.status = :status
            """)
    PaymentSummary summarizePaymentsByStatus(@Param("status") PaymentStatus status);

    @Query("""
            select new com.example.gymmembership.payment.projection.MemberPaymentSummary(
                mb.id,
                concat(mb.firstName, ' ', mb.lastName),
                count(payment),
                coalesce(sum(payment.amount.amount), 0)
            )
              from Payment payment
              join payment.membership membership
              join membership.member mb
             where payment.status = :status
             group by mb.id,
                      mb.firstName,
                      mb.lastName
            having coalesce(sum(payment.amount.amount), 0) >= :minimumAmount
             order by coalesce(sum(payment.amount.amount), 0) desc
            """)
    List<MemberPaymentSummary> findMembersWithTotalPaymentsAtLeast(
            @Param("status") PaymentStatus status,
            @Param("minimumAmount") BigDecimal minimumAmount
    );

    @Query("""
            select new com.example.gymmembership.payment.projection.PlanRevenueSummary(
                plan.id,
                plan.name,
                count(payment),
                coalesce(sum(payment.amount.amount), 0)
            )
              from Payment payment
              join payment.membership membership
              join membership.plan plan
             where payment.status = :status
             group by plan.id,
                      plan.name
            having count(payment) > 0
             order by coalesce(sum(payment.amount.amount), 0) desc
            """)
    List<PlanRevenueSummary> summarizeRevenueByPlan(@Param("status") PaymentStatus status);

    @Query(name = "Payment.findCompletedByMembership")
    List<Payment> findCompletedByMembership(
            @Param("membershipId") Long membershipId,
            @Param("status") PaymentStatus status
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Payment p
               set p.status = :archivedStatus
             where p.status = :oldStatus
            """)
    int archivePaymentsByStatus(
            @Param("oldStatus") PaymentStatus oldStatus,
            @Param("archivedStatus") PaymentStatus archivedStatus
    );

    @Query(
            value = """
                    select coalesce(sum(amount), 0)
                      from payment
                     where status = :status
                    """,
            nativeQuery = true
    )
    BigDecimal totalPaymentsByStatus(@Param("status") String status);

    @Query(
            value = """
                    select
                        count(*) as paymentCount,
                        coalesce(sum(amount), 0) as totalAmount
                      from payment
                     where status = :status
                    """,
            nativeQuery = true
    )
    PaymentTotalView summarizePaymentsByStatusNative(@Param("status") String status);

    @Query(
            value = """
                    select
                        count(*) as completedCount,
                        coalesce(sum(amount), 0) as completedTotal,
                        coalesce(avg(amount), 0) as averageAmount
                      from payment
                     where status = 'COMPLETED'
                    """,
            nativeQuery = true
    )
    DashboardPaymentSummary getPaymentSummary();

    @Query(
            value = """
                    select
                        member.id as memberId,
                        member.first_name || ' ' || member.last_name as memberName,
                        count(payment.id) as paymentCount,
                        coalesce(sum(payment.amount), 0) as totalPaid
                      from payment
                      join membership
                        on membership.id = payment.membership_id
                      join member
                        on member.id = membership.member_id
                     where payment.status = :status
                     group by member.id,
                              member.first_name,
                              member.last_name
                     order by totalPaid desc
                    """,
            nativeQuery = true
    )
    List<MemberPaymentSummaryView> summarizePaymentsByMemberNative(@Param("status") String status);

    @Query(
            value = """
                    select
                        plan.id as planId,
                        plan.name as planName,
                        count(distinct membership.id) as membershipCount,
                        coalesce(sum(payment.amount), 0) as totalRevenue
                      from membership_plan plan
                      join membership
                        on membership.plan_id = plan.id
                      left join payment
                        on payment.membership_id = membership.id
                       and payment.status = 'COMPLETED'
                     group by plan.id,
                              plan.name
                     order by totalRevenue desc
                    """,
            nativeQuery = true
    )
    List<PlanRevenueSummaryView> summarizeRevenueByPlanNative();


    @Query(
            value = """
                    select *
                      from payment
                     where metadata ->> 'provider' = :provider
                    """,
            nativeQuery = true
    )
    List<Payment> findByPaymentProvider(@Param("provider") String provider);

    @Query(
            value = """
                    select *
                      from payment
                     where metadata -> 'gateway' ->> 'statusCode' = :statusCode
                    """,
            nativeQuery = true
    )
    List<Payment> findByGatewayStatusCode(@Param("statusCode") String statusCode);

    @Query(
            value = """
                    select *
                      from payment
                     where status = 'COMPLETED'
                       and metadata ->> 'provider' = :provider
                       and metadata -> 'gateway' ->> 'statusCode' = 'APPROVED'
                     order by paid_at desc,
                              id desc
                    """,
            nativeQuery = true
    )
    List<Payment> findApprovedCompletedPaymentsByProvider(@Param("provider") String provider);
}
