package com.example.gymmembership.schema;

import com.example.gymmembership.error.DuplicateMemberEmailException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class ConstraintViolationTranslator {

    public RuntimeException translate(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();

        if (message.contains("uk_member_email_lower")
                || message.contains("uk_active_member_email_lower")) {
            return new DuplicateMemberEmailException(
                    "A member with this email already exists",
                    ex
            );
        }

        if (message.contains("uk_membership_member_start_date")) {
            return new DuplicateMembershipPeriodException(
                    "This member already has a membership starting on this date",
                    ex
            );
        }

        if (message.contains("uk_membership_one_active_per_member")) {
            return new DuplicateActiveMembershipException(
                    "This member already has an active membership",
                    ex
            );
        }

        if (message.contains("chk_payment_amount_positive")) {
            return new InvalidPaymentAmountException(
                    "Payment amount must be greater than zero",
                    ex
            );
        }

        return new DataRuleViolationException(
                "The request violates a database rule",
                ex
        );
    }
}
