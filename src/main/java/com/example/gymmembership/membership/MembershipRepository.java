package com.example.gymmembership.membership;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    long countByStatus(MembershipStatus status);

    long countByMemberId(Long memberId);

    boolean existsByMemberIdAndStatus(Long memberId, MembershipStatus status);

    List<Membership> findByMemberIdOrderByStartDateDesc(Long memberId);

    Slice<Membership> findByMemberIdOrderByStartDateDesc(Long memberId, Pageable pageable);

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
            @Param("activeStatuses") Collection<MembershipStatus> activeStatuses
    );

    default boolean existsOverlappingActiveMembership(
            Long memberId,
            LocalDate startDate,
            LocalDate endDate) {

        return existsOverlappingMembership(
                memberId,
                startDate,
                endDate,
                List.of(MembershipStatus.ACTIVE, MembershipStatus.PENDING)
        );
    }
}
