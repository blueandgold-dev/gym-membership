package com.example.gymmembership.report;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface PostgresMembershipReportRepository extends Repository<MembershipSummaryReadModel, Long> {

    @Query(
            value = """
                    with active_memberships as (
                        select id, plan_id
                        from membership
                        where status = 'ACTIVE'
                    )
                    select
                        plan.id as planId,
                        plan.name as planName,
                        count(active_memberships.id) as activeCount
                    from active_memberships
                    join membership_plan plan
                      on plan.id = active_memberships.plan_id
                    group by plan.id,
                             plan.name
                    order by activeCount desc
                    """,
            nativeQuery = true
    )
    List<PlanMembershipSummaryView> summarizeActiveMembershipsByPlan();

    @Query(
            value = """
                    with completed_payments as (
                        select membership_id, amount
                        from payment
                        where status = 'COMPLETED'
                    ),
                    revenue_by_membership as (
                        select
                            membership_id,
                            coalesce(sum(amount), 0) as total_paid
                        from completed_payments
                        group by membership_id
                    )
                    select
                        plan.id as planId,
                        plan.name as planName,
                        coalesce(sum(revenue.total_paid), 0) as totalRevenue
                    from membership membership
                    join membership_plan plan
                      on plan.id = membership.plan_id
                    left join revenue_by_membership revenue
                      on revenue.membership_id = membership.id
                    group by plan.id,
                             plan.name
                    order by totalRevenue desc
                    """,
            nativeQuery = true
    )
    List<PlanRevenueSummaryView> summarizeRevenueByPlanWithCte();

    @Query(
            value = """
                    select
                        payment.id as paymentId,
                        payment.membership_id as membershipId,
                        payment.amount as amount,
                        payment.paid_at as paidAt,
                        sum(payment.amount) over (
                            partition by payment.membership_id
                            order by payment.paid_at asc,
                                     payment.id asc
                        ) as runningTotal
                      from payment
                     where payment.status = 'COMPLETED'
                     order by payment.membership_id,
                              payment.paid_at,
                              payment.id
                    """,
            nativeQuery = true
    )
    List<MembershipPaymentRunningTotalView> findPaymentRunningTotals();
}
