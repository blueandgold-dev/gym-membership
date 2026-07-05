package com.example.gymmembership.architecture.readmodel;

import com.example.gymmembership.membership.Membership;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MembershipRevenueViewRepository extends Repository<Membership, Long> {

    @Query(
            value = """
                    select
                        membership_id as membershipId,
                        member_name as memberName,
                        plan_name as planName,
                        status as status,
                        start_date as startDate,
                        end_date as endDate,
                        total_paid as totalPaid
                      from membership_revenue_view
                     where (:status is null or status = :status)
                     order by start_date desc,
                              membership_id desc
                    """,
            nativeQuery = true
    )
    List<MembershipRevenueViewRow> findRowsByStatus(@Param("status") String status);
}
