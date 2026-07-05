package com.example.gymmembership.architecture.outbox;

import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxMembershipCommandService {

    private final MembershipRepository membershipRepository;
    private final ReliableOutboxRepository outboxRepository;

    public OutboxMembershipCommandService(
            MembershipRepository membershipRepository,
            ReliableOutboxRepository outboxRepository) {

        this.membershipRepository = membershipRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void renewMembershipWithOutbox(Long membershipId) {
        Membership membership = membershipRepository.findByIdForUpdate(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        membership.renewUntil(membership.getEndDate().plusMonths(1));

        String payload = """
                {
                  "membershipId": %d,
                  "memberId": %d,
                  "newEndDate": "%s"
                }
                """.formatted(
                membership.getId(),
                membership.getMember().getId(),
                membership.getEndDate()
        );

        outboxRepository.save(ReliableOutboxEvent.pending(
                "Membership",
                membership.getId(),
                "MembershipRenewedEvent",
                payload
        ));
    }
}
