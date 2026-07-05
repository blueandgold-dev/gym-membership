package com.example.gymmembership.testsupport;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.Money;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public class PersistenceFixtures {

    private final TestEntityManager entityManager;
    private int emailSequence = 1;

    public PersistenceFixtures(TestEntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Member persistMember(String firstName, String lastName, String email) {
        Member member = MemberFixture.aMember()
                .named(firstName, lastName)
                .withEmail(email)
                .build();
        entityManager.persist(member);
        return member;
    }

    public Member persistMember() {
        return persistMember("Ana", "Santos", "member" + emailSequence++ + "@example.com");
    }

    public MembershipPlan persistPlan(String name, int durationMonths) {
        MembershipPlan plan = MembershipPlanFixture.aPlan()
                .named(name)
                .lastingMonths(durationMonths)
                .build();
        entityManager.persist(plan);
        return plan;
    }

    public Membership persistMembership(
            Member member,
            MembershipPlan plan,
            MembershipStatus status,
            LocalDate startDate,
            LocalDate endDate) {

        Membership membership = new Membership(plan, startDate, endDate);
        member.addMembership(membership);
        if (status == MembershipStatus.ACTIVE) {
            membership.activate();
        } else if (status == MembershipStatus.CANCELLED) {
            membership.cancel();
        }
        entityManager.persist(membership);
        return membership;
    }

    public Membership persistActiveMembership() {
        Member member = persistMember();
        MembershipPlan plan = persistPlan("Monthly", 1);
        return persistMembership(
                member,
                plan,
                MembershipStatus.ACTIVE,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31)
        );
    }

    public Payment persistCompletedPayment(Membership membership, BigDecimal amount) {
        Payment payment = new Payment(new Money(amount, Currency.getInstance("USD")));
        payment.complete();
        membership.addPayment(payment);
        entityManager.persist(payment);
        return payment;
    }

    public void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
