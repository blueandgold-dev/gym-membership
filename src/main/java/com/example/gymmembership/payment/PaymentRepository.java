package com.example.gymmembership.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    long countByStatus(PaymentStatus status);

    List<Payment> findByMembershipId(Long membershipId);
}
