package com.example.gymmembership.architecture.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReliableOutboxRepository extends JpaRepository<ReliableOutboxEvent, UUID> {

    List<ReliableOutboxEvent> findTop50ByStatusOrderByCreatedAtAscIdAsc(OutboxStatus status);
}
