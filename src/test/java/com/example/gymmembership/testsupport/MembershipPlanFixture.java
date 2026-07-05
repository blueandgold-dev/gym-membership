package com.example.gymmembership.testsupport;

import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.shared.Money;

import java.math.BigDecimal;
import java.util.Currency;

public class MembershipPlanFixture {

    private String name = "Monthly";
    private int durationMonths = 1;
    private BigDecimal price = new BigDecimal("50.00");

    public static MembershipPlanFixture aPlan() {
        return new MembershipPlanFixture();
    }

    public MembershipPlanFixture named(String name) {
        this.name = name;
        return this;
    }

    public MembershipPlanFixture lastingMonths(int durationMonths) {
        this.durationMonths = durationMonths;
        return this;
    }

    public MembershipPlanFixture pricedAt(String amount) {
        this.price = new BigDecimal(amount);
        return this;
    }

    public MembershipPlan build() {
        return new MembershipPlan(
                name,
                durationMonths,
                new Money(price, Currency.getInstance("USD"))
        );
    }
}
