package com.example.gymmembership.config;

import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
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

    public DevelopmentDataLoader(MemberRepository memberRepository, MembershipPlanRepository planRepository) {
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        EmailAddress email = new EmailAddress("anna.santos@example.com");
        if (!memberRepository.existsByEmail(email)) {
            memberRepository.save(new Member("Anna", "Santos", email, LocalDate.of(1995, 8, 21)));
        }

        if (!planRepository.existsByNameIgnoreCase("Annual Plan")) {
            planRepository.save(new MembershipPlan(
                    "Annual Plan",
                    12,
                    new Money(new BigDecimal("12000.00"), Currency.getInstance("PHP"))));
        }
    }
}
