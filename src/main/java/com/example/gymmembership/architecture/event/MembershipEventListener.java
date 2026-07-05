package com.example.gymmembership.architecture.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MembershipEventListener {

    private static final Logger log = LoggerFactory.getLogger(MembershipEventListener.class);

    private final EmailService emailService;

    public MembershipEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(MembershipRenewedEvent event) {
        try {
            emailService.sendRenewalReceipt(
                    event.memberId(),
                    event.membershipId(),
                    event.newEndDate()
            );
        } catch (Exception ex) {
            log.warn(
                    "Failed to send renewal receipt for membership {}",
                    event.membershipId(),
                    ex
            );
        }
    }
}
