package com.example.gymmembership.membership;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    @Query("""
            select count(m) > 0
            from Membership m
            where m.member.id = :memberId
              and m.status in :activeStatuses
              and m.endDate >= :startDate
              and m.startDate <= :endDate
            """)
    boolean existsOverlappingMembership(
            @Param("memberId") Long memberId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeStatuses") java.util.Collection<MembershipStatus> activeStatuses
    );
}
