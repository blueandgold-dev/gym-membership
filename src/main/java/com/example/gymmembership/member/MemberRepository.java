package com.example.gymmembership.member;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(EmailAddress email);

    Optional<Member> findByEmail(EmailAddress email);

    List<Member> findByActiveTrue();

    Page<Member> findByActiveTrue(Pageable pageable);

    long countByActiveTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Member m
               set m.active = false
             where m.id in :memberIds
               and m.active = true
            """)
    int deactivateMembers(@Param("memberIds") Collection<Long> memberIds);
}
