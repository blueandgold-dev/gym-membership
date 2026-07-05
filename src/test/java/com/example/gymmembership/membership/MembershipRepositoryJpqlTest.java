package com.example.gymmembership.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.projection.MembershipStatusSummary;
import com.example.gymmembership.membership.projection.MembershipSummary;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipRepositoryJpqlTest extends PostgreSqlDataJpaTest {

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
    void shouldMapMembershipSummaryProjection() {
        Member member = fixtures.persistMember("Ana", "Santos", "ana-summary@example.com");
        MembershipPlan plan = fixtures.persistPlan("Monthly Summary", 1);
        Membership membership = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.flushAndClear();

        List<MembershipSummary> rows = membershipRepository.findMembershipSummaries();

        assertThat(rows)
                .filteredOn(row -> row.membershipId().equals(membership.getId()))
                .singleElement()
                .satisfies(row -> {
                    assertThat(row.memberName()).isEqualTo("Ana Santos");
                    assertThat(row.planName()).isEqualTo("Monthly Summary");
                    assertThat(row.status()).isEqualTo(MembershipStatus.ACTIVE);
                });
    }

    @Test
    void shouldCountMembershipsByStatus() {
        Member member = fixtures.persistMember("Ben", "Cruz", "ben-count@example.com");
        MembershipPlan plan = fixtures.persistPlan("Count Plan", 1);
        fixtures.persistMembership(member, plan, MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));
        fixtures.persistMembership(member, plan, MembershipStatus.PENDING,
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31));
        fixtures.flushAndClear();

        List<MembershipStatusSummary> result = membershipRepository.countMembershipsByStatus();

        assertThat(result)
                .anySatisfy(row -> {
                    assertThat(row.status()).isEqualTo(MembershipStatus.ACTIVE);
                    assertThat(row.total()).isEqualTo(1);
                })
                .anySatisfy(row -> {
                    assertThat(row.status()).isEqualTo(MembershipStatus.PENDING);
                    assertThat(row.total()).isEqualTo(1);
                });
    }

    @Test
    void shouldFetchMemberAndPlanForDetailQuery() {
        Member member = fixtures.persistMember("Dina", "Lopez", "dina@example.com");
        MembershipPlan plan = fixtures.persistPlan("Fetch Plan", 1);
        Membership membership = fixtures.persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.flushAndClear();

        Membership result = membershipRepository.findMembershipDetails(membership.getId()).orElseThrow();

        PersistenceUnitUtil util = entityManager.getEntityManager()
                .getEntityManagerFactory()
                .getPersistenceUnitUtil();

        assertThat(util.isLoaded(result.getMember())).isTrue();
        assertThat(util.isLoaded(result.getPlan())).isTrue();
    }
}
