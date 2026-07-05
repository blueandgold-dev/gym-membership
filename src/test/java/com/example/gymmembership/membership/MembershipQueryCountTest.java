package com.example.gymmembership.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.performance.MembershipRow;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipQueryCountTest extends PostgreSqlDataJpaTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Autowired
    MembershipRepository membershipRepository;

    PersistenceFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures = new PersistenceFixtures(entityManager);
    }

    @Test
    void shouldLoadMembershipRowsWithoutEntityLoading() {
        Member member = fixtures.persistMember("Ana", "Santos", "ana-query-count@example.com");
        MembershipPlan plan = fixtures.persistPlan("Query Count Plan", 1);

        for (int i = 0; i < 25; i++) {
            fixtures.persistMembership(
                    member,
                    plan,
                    MembershipStatus.ACTIVE,
                    LocalDate.of(2026, 7, 1).plusDays(i),
                    LocalDate.of(2026, 7, 31).plusDays(i)
            );
        }
        fixtures.flushAndClear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        Page<MembershipRow> page = membershipRepository.findRowsByStatusForPerformance(
                MembershipStatus.ACTIVE,
                PageRequest.of(0, 10)
        );

        assertThat(page.getContent()).hasSize(10);
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
        assertThat(statistics.getEntityLoadCount()).isEqualTo(0);
    }
}
