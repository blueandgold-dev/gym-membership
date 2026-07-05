package com.example.gymmembership.membership;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.Money;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("Chapter 10 example: enable locally when demonstrating real blocking behavior.")
class MembershipPessimisticLockingExampleTest extends PostgreSqlDataJpaTest {

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldBlockSecondTransactionWhileFirstTransactionHoldsWriteLock() throws Exception {
        Long membershipId = createActiveMembership();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch lockAcquired = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);

        try {
            Future<?> first = executor.submit(() -> holdWriteLock(membershipId, lockAcquired, releaseLock));
            assertThat(lockAcquired.await(5, TimeUnit.SECONDS)).isTrue();

            Future<?> second = executor.submit(() -> lockAndTouch(membershipId));
            Thread.sleep(300);

            assertThat(second.isDone()).isFalse();

            releaseLock.countDown();
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
    }

    private void holdWriteLock(Long membershipId, CountDownLatch lockAcquired, CountDownLatch releaseLock) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            em.find(Membership.class, membershipId, LockModeType.PESSIMISTIC_WRITE);
            lockAcquired.countDown();
            releaseLock.await(5, TimeUnit.SECONDS);
            em.getTransaction().commit();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        } finally {
            em.close();
        }
    }

    private void lockAndTouch(Long membershipId) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            Membership membership = em.find(Membership.class, membershipId, LockModeType.PESSIMISTIC_WRITE);
            membership.renewUntil(LocalDate.of(2026, 8, 31));
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    private Long createActiveMembership() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            Member member = new Member("Ana", "Santos", new EmailAddress("ana-pessimistic@example.com"), null);
            MembershipPlan plan = new MembershipPlan(
                    "Pessimistic Plan",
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
}
