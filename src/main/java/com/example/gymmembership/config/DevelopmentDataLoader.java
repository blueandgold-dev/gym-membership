package com.example.gymmembership.config;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import com.example.gymmembership.shared.Money;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

@Component
@Profile("dev")
public class DevelopmentDataLoader implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;

    public DevelopmentDataLoader(
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            MembershipRepository membershipRepository) {
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        EmailAddress email = new EmailAddress("anna.santos@example.com");

        Member member = memberRepository.findByEmail(email)
                .orElseGet(() -> memberRepository.save(
                        new Member("Anna", "Santos", email, LocalDate.of(1995, 8, 21))));

        MembershipPlan plan = planRepository.findByNameIgnoreCase("Annual Plan")
                .orElseGet(() -> planRepository.save(new MembershipPlan(
                        "Annual Plan",
                        12,
                        new Money(new BigDecimal("12000.00"), Currency.getInstance("PHP")))));

        if (member.getMemberships().isEmpty()) {
            LocalDate startDate = LocalDate.now();
            Membership membership = new Membership(
                    plan,
                    startDate,
                    startDate.plusMonths(plan.getDurationMonths()).minusDays(1));

            member.addMembership(membership);
            membership.activate();

            Payment payment = new Payment(
                    new Money(new BigDecimal("12000.00"), Currency.getInstance("PHP")));
            payment.complete();
            membership.addPayment(payment);

            membershipRepository.save(membership);
        }
    }
}
