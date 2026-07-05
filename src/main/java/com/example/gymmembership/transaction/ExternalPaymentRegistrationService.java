package com.example.gymmembership.transaction;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

@Service
public class ExternalPaymentRegistrationService {

    private final MembershipTransactionService membershipTransactionService;

    public ExternalPaymentRegistrationService(MembershipTransactionService membershipTransactionService) {
        this.membershipTransactionService = membershipTransactionService;
    }

    public void chargeThenRecordSuccessfulRegistration(
            Long memberId,
            Long planId,
            LocalDate startDate,
            BigDecimal amount,
            Currency currency) throws PaymentGatewayException {

        MembershipTransactionService.chargeExternalGateway(amount);
        membershipTransactionService.registerWithInitialPayment(memberId, planId, startDate, amount, currency);
    }
}
