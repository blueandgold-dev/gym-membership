package com.example.gymmembership.membership;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.Money;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MembershipOptimisticLockingTest extends PostgreSqlDataJpaTest {

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldRejectStaleMembershipUpdate() {
        Long membershipId = createActiveMembership();

        Membership firstCopy = loadDetached(membershipId);
        Membership secondCopy = loadDetached(membershipId);

        updateAndCommit(firstCopy, LocalDate.of(2026, 8, 31));

        assertThatThrownBy(() -> cancelAndCommit(secondCopy))
                .isInstanceOfAny(OptimisticLockException.class, RollbackException.class);

        Membership reloaded = loadDetached(membershipId);
        assertThat(reloaded.getEndDate()).isEqualTo(LocalDate.of(2026, 8, 31));
        assertThat(reloaded.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
    }

    private Long createActiveMembership() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();

            Member member = new Member(
                    "Ana",
                    "Santos",
                    new EmailAddress("ana-lock@example.com"),
                    null
            );
            MembershipPlan plan = new MembershipPlan(
                    "Lock Plan",
                    1,
                    new Money(new BigDecimal("50.00"), Currency.getInstance("USD"))
            );
            Membership membership = new Membership(
                    plan,
                    LocalDate.of(2026, 7, 1),
                    LocalDate.of(2026, 7, 31)
            );
            member.addMembership(membership);
            membership.activate();

            em.persist(plan);
            em.persist(member);
            em.persist(membership);
            em.getTransaction().commit();

            return membership.getId();
        } finally {
            em.close();
        }
    }

    private Membership loadDetached(Long membershipId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            Membership membership = em.find(Membership.class, membershipId);
            em.detach(membership);
            em.getTransaction().commit();
            return membership;
        } finally {
            em.close();
        }
    }

    private void updateAndCommit(Membership membership, LocalDate newEndDate) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            membership.renewUntil(newEndDate);
            em.merge(membership);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    private void cancelAndCommit(Membership membership) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            membership.cancel();
            em.merge(membership);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
