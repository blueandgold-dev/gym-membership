package com.example.gymmembership.architecture.outbox;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class OutboxPublisher {

    private final ReliableOutboxRepository outboxRepository;
    private final MessagePublisher messagePublisher;

    public OutboxPublisher(
            ReliableOutboxRepository outboxRepository,
            MessagePublisher messagePublisher) {

        this.outboxRepository = outboxRepository;
        this.messagePublisher = messagePublisher;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {
        List<ReliableOutboxEvent> events =
                outboxRepository.findTop50ByStatusOrderByCreatedAtAscIdAsc(OutboxStatus.PENDING);

        for (ReliableOutboxEvent event : events) {
            try {
                messagePublisher.publish(event.getEventType(), event.getPayload());
                event.markProcessed();
            } catch (Exception ex) {
                event.markFailed(ex.getMessage());
            }
        }
    }
}
