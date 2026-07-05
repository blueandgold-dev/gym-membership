package com.example.gymmembership.capstone.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CapstoneMembershipEventListener {

    private static final Logger log = LoggerFactory.getLogger(CapstoneMembershipEventListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRenewed(MembershipRenewedEvent event) {
        log.info("Membership renewed. membershipId={}, memberId={}, newEndDate={}",
                event.membershipId(), event.memberId(), event.newEndDate());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSuspended(MembershipSuspendedEvent event) {
        log.info("Membership suspended. membershipId={}, memberId={}, reason={}",
                event.membershipId(), event.memberId(), event.reason());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReactivated(MembershipReactivatedEvent event) {
        log.info("Membership reactivated. membershipId={}, memberId={}",
                event.membershipId(), event.memberId());
    }
}
