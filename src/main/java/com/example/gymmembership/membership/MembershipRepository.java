package com.example.gymmembership.membership;

import com.example.gymmembership.membership.projection.MembershipDetailView;
import com.example.gymmembership.membership.projection.MembershipDisplayView;
import com.example.gymmembership.membership.projection.MembershipStatusSummary;
import com.example.gymmembership.membership.projection.MembershipSummary;
import com.example.gymmembership.membership.projection.MembershipSummaryView;
import com.example.gymmembership.plan.projection.PlanMembershipSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long>,
        JpaSpecificationExecutor<Membership>,
        QuerydslPredicateExecutor<Membership> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
            @QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000")
    })
    @Query("""
            select m
              from Membership m
             where m.id = :membershipId
            """)
    Optional<Membership> findByIdForUpdate(@Param("membershipId") Long membershipId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
            @QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000")
    })
    @Query("""
            select m
              from Membership m
              join fetch m.plan
             where m.id = :membershipId
            """)
    Optional<Membership> findByIdForRenewal(@Param("membershipId") Long membershipId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Membership m
               set m.status = :expiredStatus
             where m.id = :membershipId
               and m.status = :activeStatus
               and m.endDate < :today
            """)
    int expireIfStillEligible(
            @Param("membershipId") Long membershipId,
            @Param("activeStatus") MembershipStatus activeStatus,
            @Param("expiredStatus") MembershipStatus expiredStatus,
            @Param("today") LocalDate today
    );

    @Query("""
            select m.id
              from Membership m
             where m.status = :status
               and m.endDate < :today
             order by m.endDate asc,
                      m.id asc
            """)
    Slice<Long> findIdsEligibleForExpiration(
            @Param("status") MembershipStatus status,
            @Param("today") LocalDate today,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Membership m
               set m.status = :newStatus
             where m.id = :membershipId
               and m.status = :expectedStatus
            """)
    int changeStatusIfCurrent(
            @Param("membershipId") Long membershipId,
            @Param("expectedStatus") MembershipStatus expectedStatus,
            @Param("newStatus") MembershipStatus newStatus
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Membership m
               set m.status = :cancelledStatus
             where m.id = :membershipId
               and m.status in :allowedStatuses
            """)
    int cancelIfAllowed(
            @Param("membershipId") Long membershipId,
            @Param("allowedStatuses") Collection<MembershipStatus> allowedStatuses,
            @Param("cancelledStatus") MembershipStatus cancelledStatus
    );

    long countByStatus(MembershipStatus status);

    long countByMemberId(Long memberId);

    long countByPlanId(Long planId);

    long countByPlanIdAndStatus(Long planId, MembershipStatus status);

    long countByEndDateBetweenAndStatus(LocalDate from, LocalDate to, MembershipStatus status);

    boolean existsByMemberIdAndStatus(Long memberId, MembershipStatus status);

    boolean existsByMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long memberId,
            MembershipStatus status,
            LocalDate startBoundary,
            LocalDate endBoundary
    );

    List<Membership> findByMemberIdOrderByStartDateDesc(Long memberId);

    Slice<Membership> findByMemberIdOrderByStartDateDesc(Long memberId, Pageable pageable);

    List<Membership> findByMemberLastName(String lastName);

    List<Membership> findByMemberFirstNameAndMemberLastName(String firstName, String lastName);

    List<Membership> findByStartDateBetween(LocalDate from, LocalDate to);

    List<Membership> findByEndDateBefore(LocalDate date);

    List<Membership> findByEndDateAfter(LocalDate date);

    List<Membership> findByEndDateLessThanEqual(LocalDate date);

    List<Membership> findByStartDateGreaterThanEqual(LocalDate date);

    List<Membership> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate date1, LocalDate date2);

    List<Membership> findByEndDateBetweenAndStatus(LocalDate from, LocalDate to, MembershipStatus status);

    List<Membership> findByEndDateBetweenAndStatus(LocalDate from, LocalDate to, MembershipStatus status, Sort sort);

    List<Membership> findByStatusAndEndDateBetween(MembershipStatus status, LocalDate from, LocalDate to);

    List<Membership> findByStatusIn(Collection<MembershipStatus> statuses);

    List<Membership> findByMemberIdAndStatusIn(Long memberId, Collection<MembershipStatus> statuses);

    List<Membership> findByMemberIdAndStatusIn(Long memberId, Collection<MembershipStatus> statuses, Sort sort);

    <T> List<T> findByMemberId(Long memberId, Class<T> type);

    <T> List<T> findByStatus(MembershipStatus status, Class<T> type);

    <T> List<T> findByMemberIdOrderByStartDateDesc(Long memberId, Class<T> type);

    Optional<MembershipDetailView> findProjectedById(Long id);

    List<MembershipSummaryView> findProjectedByMemberIdOrderByStartDateDesc(Long memberId);

    List<MembershipDisplayView> findDisplayByStatus(MembershipStatus status);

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

    @Query("""
            select m
              from Membership m
             where m.status = :status
            """)
    List<Membership> findByMembershipStatus(@Param("status") MembershipStatus status);

    @Query("""
            select m
              from Membership m
             where m.member.id = :memberId
               and m.status = :status
            """)
    List<Membership> findMemberMembershipsByStatus(
            @Param("memberId") Long memberId,
            @Param("status") MembershipStatus status
    );

    @Query("""
            select m
              from Membership m
             where m.member.id = :memberId
             order by m.startDate desc,
                      m.id desc
            """)
    List<Membership> findMembershipHistory(@Param("memberId") Long memberId);

    @Query("""
            select m
              from Membership m
             where m.member.id = :memberId
               and m.status in :statuses
               and m.startDate <= :targetDate
               and m.endDate >= :targetDate
             order by m.endDate asc,
                      m.id asc
            """)
    List<Membership> findActiveMembershipsOnDate(
            @Param("memberId") Long memberId,
            @Param("statuses") Collection<MembershipStatus> statuses,
            @Param("targetDate") LocalDate targetDate
    );

    @Query("""
            select m
              from Membership m
              join m.member mb
              join m.plan plan
             where mb.id = :memberId
               and plan.active = true
            """)
    List<Membership> findActivePlanMemberships(@Param("memberId") Long memberId);

    @Query("""
            select m
              from Membership m
              join m.member mb
              join m.plan plan
             where lower(mb.lastName) = lower(:lastName)
               and plan.name = :planName
             order by m.startDate desc
            """)
    List<Membership> findMembershipsByMemberAndPlan(
            @Param("lastName") String lastName,
            @Param("planName") String planName
    );

    @Query("""
            select m
              from Membership m
              join fetch m.member
              join fetch m.plan
             where m.id = :membershipId
            """)
    Optional<Membership> findMembershipDetails(@Param("membershipId") Long membershipId);

    @Query("""
            select distinct m
              from Membership m
              join fetch m.member
              join fetch m.plan
              left join fetch m.payments
             where m.id = :membershipId
            """)
    Optional<Membership> findMembershipWithPayments(@Param("membershipId") Long membershipId);

    @Query("""
            select new com.example.gymmembership.membership.projection.MembershipSummary(
                m.id,
                concat(mb.firstName, ' ', mb.lastName),
                plan.name,
                m.startDate,
                m.endDate,
                m.status
            )
              from Membership m
              join m.member mb
              join m.plan plan
             order by m.startDate desc,
                      m.id desc
            """)
    List<MembershipSummary> findMembershipSummaries();

    @Query("""
            select new com.example.gymmembership.membership.projection.MembershipStatusSummary(
                m.status,
                count(m)
            )
              from Membership m
             group by m.status
             order by m.status
            """)
    List<MembershipStatusSummary> countMembershipsByStatus();

    @Query("""
            select new com.example.gymmembership.plan.projection.PlanMembershipSummary(
                plan.id,
                plan.name,
                count(m)
            )
              from Membership m
              join m.plan plan
             group by plan.id,
                      plan.name
             order by count(m) desc
            """)
    List<PlanMembershipSummary> countMembershipsByPlan();

    @Query(name = "Membership.findActiveByMember")
    List<Membership> findActiveByMember(
            @Param("memberId") Long memberId,
            @Param("status") MembershipStatus status
    );

    @Query(name = "Membership.findMembershipHistoryNamed")
    List<Membership> findMembershipHistoryNamed(@Param("memberId") Long memberId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Membership m
               set m.status = :expiredStatus
             where m.status = :activeStatus
               and m.endDate < :today
            """)
    int markExpiredMemberships(
            @Param("activeStatus") MembershipStatus activeStatus,
            @Param("expiredStatus") MembershipStatus expiredStatus,
            @Param("today") LocalDate today
    );

    @Query(
            value = """
                    select *
                      from membership
                     where status = :status
                    """,
            nativeQuery = true
    )
    List<Membership> findMembershipsByStatusNative(@Param("status") String status);

    @Query(
            value = """
                    select *
                      from membership
                     where member_id = :memberId
                       and status = :status
                     order by start_date desc,
                              id desc
                    """,
            nativeQuery = true
    )
    List<Membership> findMemberMembershipsNative(
            @Param("memberId") Long memberId,
            @Param("status") String status
    );

    @Query(
            value = """
                    select *
                      from membership
                     where end_date < :today
                       and status = 'ACTIVE'
                    """,
            nativeQuery = true
    )
    List<Membership> findExpiredActiveMembershipsNative(@Param("today") LocalDate today);

    @Query(
            value = """
                    select count(*)
                      from membership
                     where status = :status
                    """,
            nativeQuery = true
    )
    long countMembershipsByStatusNative(@Param("status") String status);

    @Query(
            value = """
                    select m.*
                      from membership m
                      join member mb
                        on mb.id = m.member_id
                      join membership_plan p
                        on p.id = m.plan_id
                     where m.status = :status
                       and p.active = true
                     order by m.start_date desc,
                              m.id desc
                    """,
            countQuery = """
                    select count(*)
                      from membership m
                      join member mb
                        on mb.id = m.member_id
                      join membership_plan p
                        on p.id = m.plan_id
                     where m.status = :status
                       and p.active = true
                    """,
            nativeQuery = true
    )
    Page<Membership> findMembershipsByStatusNative(
            @Param("status") String status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"member", "plan"})
    List<Membership> findByStatusOrderByStartDateDescIdDesc(MembershipStatus status);

    @EntityGraph(value = "Membership.withMemberAndPlan")
    Page<Membership> findPageByStatus(MembershipStatus status, Pageable pageable);

    @EntityGraph(value = "Membership.withMemberPlanAndPayments")
    Optional<Membership> findWithMemberPlanAndPaymentsById(Long id);

    Slice<Membership> findSliceByStatusOrderByStartDateDescIdDesc(
            MembershipStatus status,
            Pageable pageable
    );

    @Query(
            value = """
                    select new com.example.gymmembership.performance.MembershipRow(
                        m.id,
                        concat(member.firstName, ' ', member.lastName),
                        plan.name,
                        m.status,
                        m.startDate,
                        m.endDate
                    )
                      from Membership m
                      join m.member member
                      join m.plan plan
                     where m.status = :status
                     order by m.startDate desc,
                              m.id desc
                    """,
            countQuery = """
                    select count(m)
                      from Membership m
                     where m.status = :status
                    """
    )
    Page<com.example.gymmembership.performance.MembershipRow> findRowsByStatusForPerformance(
            @Param("status") MembershipStatus status,
            Pageable pageable
    );

    @Query("""
            select new com.example.gymmembership.performance.MembershipRow(
                m.id,
                concat(member.firstName, ' ', member.lastName),
                plan.name,
                m.status,
                m.startDate,
                m.endDate
            )
              from Membership m
              join m.member member
              join m.plan plan
             where m.status = :status
               and (
                    :lastStartDate is null
                 or m.startDate < :lastStartDate
                 or (m.startDate = :lastStartDate and m.id < :lastId)
               )
             order by m.startDate desc,
                      m.id desc
            """)
    List<com.example.gymmembership.performance.MembershipRow> findNextRowsByStatus(
            @Param("status") MembershipStatus status,
            @Param("lastStartDate") LocalDate lastStartDate,
            @Param("lastId") Long lastId,
            Pageable pageable
    );

    @Query("""
            select m.id
              from Membership m
             where m.status = :status
               and m.endDate < :today
             order by m.id asc
            """)
    Slice<Long> findExpiredActiveIds(
            @Param("status") MembershipStatus status,
            @Param("today") LocalDate today,
            Pageable pageable
    );

}
