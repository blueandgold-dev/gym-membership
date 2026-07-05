package com.example.gymmembership.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.search.MembershipSearchCriteria;
import com.example.gymmembership.membership.search.MembershipSpecifications;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipSpecificationTest extends PostgreSqlDataJpaTest {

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
    void shouldFilterByStatusPlanAndStartDate() {
        Member member = fixtures.persistMember("Ana", "Santos", "ana-spec@example.com");
        MembershipPlan monthly = fixtures.persistPlan("Monthly Spec", 1);
        MembershipPlan annual = fixtures.persistPlan("Annual Spec", 12);

        Membership expected = fixtures.persistMembership(
                member,
                monthly,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
        fixtures.persistMembership(member, monthly, MembershipStatus.PENDING,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));
        fixtures.persistMembership(member, annual, MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));
        fixtures.persistMembership(member, monthly, MembershipStatus.ACTIVE,
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        fixtures.flushAndClear();

        MembershipSearchCriteria criteria = new MembershipSearchCriteria(
                null,
                monthly.getId(),
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                null
        );

        assertThat(membershipRepository.findAll(MembershipSpecifications.search(criteria)))
                .extracting(Membership::getId)
                .containsExactly(expected.getId());
    }

    @Test
    void shouldIgnoreMissingCriteriaAndPageResults() {
        Member member = fixtures.persistMember("Ben", "Cruz", "ben-spec@example.com");
        MembershipPlan plan = fixtures.persistPlan("Spec Plan", 1);
        fixtures.persistMembership(member, plan, MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));
        fixtures.persistMembership(member, plan, MembershipStatus.PENDING,
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31));
        fixtures.flushAndClear();

        MembershipSearchCriteria criteria = new MembershipSearchCriteria(null, null, null, null, null);

        Page<Membership> page = membershipRepository.findAll(
                MembershipSpecifications.search(criteria),
                PageRequest.of(0, 1, Sort.by("startDate").descending().and(Sort.by("id").descending()))
        );

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent().getFirst().getStartDate()).isEqualTo(LocalDate.of(2026, 8, 1));
    }
}
