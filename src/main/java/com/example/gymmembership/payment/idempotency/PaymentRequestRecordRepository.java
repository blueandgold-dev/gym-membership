package com.example.gymmembership.payment.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRequestRecordRepository extends JpaRepository<PaymentRequestRecord, Long> {

    Optional<PaymentRequestRecord> findByIdempotencyKey(String idempotencyKey);
}
