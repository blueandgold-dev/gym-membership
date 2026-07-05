package com.example.gymmembership.member;

import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberPaginationAndConstraintTest extends PostgreSqlDataJpaTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    MemberRepository memberRepository;

    PersistenceFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures = new PersistenceFixtures(entityManager);
    }

    @Test
    void shouldPageMembersWithStableOrdering() {
        Member ana = fixtures.persistMember("Ana", "Santos", "ana-page@example.com");
        Member ben = fixtures.persistMember("Ben", "Santos", "ben-page@example.com");
        Member cara = fixtures.persistMember("Cara", "Reyes", "cara-page@example.com");
        fixtures.flushAndClear();

        Page<Member> page = memberRepository.findAll(
                PageRequest.of(
                        0,
                        3,
                        Sort.by("lastName").ascending()
                                .and(Sort.by("firstName").ascending())
                                .and(Sort.by("id").ascending())
                )
        );

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent())
                .extracting(Member::getId)
                .containsExactly(cara.getId(), ana.getId(), ben.getId());
    }

    @Test
    void shouldRejectDuplicateEmail() {
        memberRepository.saveAndFlush(new Member(
                "Ana",
                "Santos",
                new EmailAddress("duplicate@example.com"),
                null
        ));

        assertThatThrownBy(() -> memberRepository.saveAndFlush(new Member(
                "Ben",
                "Cruz",
                new EmailAddress("duplicate@example.com"),
                null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }
}
