package com.example.gymmembership.member;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByEmail(EmailAddress email);
    Optional<Member> findByEmail(EmailAddress email);
}
