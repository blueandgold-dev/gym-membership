package com.example.gymmembership.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipRepositoryDerivedQueryTest extends PostgreSqlDataJpaTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    MembershipRepository membershipRepository;

    PersistenceFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures = new PersistenceFixtures(entityManager);
    }

    @Test
    void shouldFindOnlyMatchingMemberAndStatus() {
        Member ana = fixtures.persistMember("Ana", "Santos", "ana@example.com");
        Member ben = fixtures.persistMember("Ben", "Cruz", "ben@example.com");
        MembershipPlan plan = fixtures.persistPlan("Monthly", 1);

        Membership expected = fixtures.persistMembership(
                ana,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.persistMembership(
                ana,
                plan,
                MembershipStatus.PENDING,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31)
        );
        fixtures.persistMembership(
                ben,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.flushAndClear();

        List<Membership> result = membershipRepository.findByMemberIdAndStatusIn(
                ana.getId(),
                List.of(MembershipStatus.ACTIVE)
        );

        assertThat(result)
                .extracting(Membership::getId)
                .containsExactly(expected.getId());
    }

    @Test
    void shouldIncludeDateRangeBoundaries() {
        Member member = fixtures.persistMember("Ana", "Santos", "ana-boundary@example.com");
        MembershipPlan plan = fixtures.persistPlan("Boundary Plan", 1);

        Membership firstBoundary = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10)
        );
        Membership secondBoundary = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 20)
        );
        fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 21)
        );
        fixtures.flushAndClear();

        List<Membership> result = membershipRepository.findByEndDateBetweenAndStatus(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 20),
                MembershipStatus.ACTIVE
        );

        assertThat(result)
                .extracting(Membership::getId)
                .containsExactlyInAnyOrder(firstBoundary.getId(), secondBoundary.getId());
    }

    @Test
    void shouldReturnHistoryNewestFirst() {
        Member member = fixtures.persistMember("Cara", "Reyes", "cara@example.com");
        MembershipPlan plan = fixtures.persistPlan("History Plan", 1);

        Membership older = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31)
        );
        Membership newer = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.flushAndClear();

        List<Membership> result = membershipRepository.findByMemberIdOrderByStartDateDesc(member.getId());

        assertThat(result)
                .extracting(Membership::getId)
                .containsExactly(newer.getId(), older.getId());
    }
}
