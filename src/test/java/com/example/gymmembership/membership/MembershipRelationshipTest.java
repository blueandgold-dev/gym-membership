package com.example.gymmembership.membership;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MembershipRelationshipTest {

    private static final Currency PHP = Currency.getInstance("PHP");

    @Test
    void helperMethodsKeepBothSidesSynchronized() {
        Member member = new Member(
                "Anna",
                "Santos",
                new EmailAddress("anna@example.com"),
                LocalDate.of(1995, 8, 21));
        MembershipPlan plan = new MembershipPlan(
                "Annual Plan",
                12,
                new Money(new BigDecimal("12000.00"), PHP));
        Membership membership = new Membership(
                plan,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31));
        Payment payment = new Payment(
                new Money(new BigDecimal("12000.00"), PHP));

        member.addMembership(membership);
        membership.addPayment(payment);

        assertThat(member.getMemberships()).containsExactly(membership);
        assertThat(membership.getMember()).isSameAs(member);
        assertThat(membership.getPayments()).containsExactly(payment);
        assertThat(payment.getMembership()).isSameAs(membership);
    }

    @Test
    void rejectsInvalidDateRange() {
        MembershipPlan plan = new MembershipPlan(
                "Monthly Plan",
                1,
                new Money(new BigDecimal("1500.00"), PHP));

        assertThatThrownBy(() -> new Membership(
                plan,
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 1, 31)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Membership dates are invalid");
    }

    @Test
    void detectsOverlappingDates() {
        MembershipPlan plan = new MembershipPlan(
                "Monthly Plan",
                1,
                new Money(new BigDecimal("1500.00"), PHP));
        Membership membership = new Membership(
                plan,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31));

        assertThat(membership.overlaps(
                LocalDate.of(2026, 1, 20),
                LocalDate.of(2026, 2, 20))).isTrue();
        assertThat(membership.overlaps(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28))).isFalse();
    }
}
