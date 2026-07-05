package com.example.gymmembership.membership.history;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MembershipStatusHistoryRepository
        extends JpaRepository<MembershipStatusHistory, Long> {

    @Query("""
            select new com.example.gymmembership.membership.history.MembershipStatusHistoryRow(
                h.oldStatus,
                h.newStatus,
                h.reason,
                h.changedAt,
                h.changedBy
            )
              from MembershipStatusHistory h
             where h.membership.id = :membershipId
             order by h.changedAt desc,
                      h.id desc
            """)
    List<MembershipStatusHistoryRow> findRowsByMembershipId(
            @Param("membershipId") Long membershipId
    );
}
