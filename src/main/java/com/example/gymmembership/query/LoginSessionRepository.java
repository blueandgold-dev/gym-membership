package com.example.gymmembership.query;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            delete from LoginSession s
             where s.expiresAt < :cutoff
            """)
    int deleteExpiredSessions(@Param("cutoff") Instant cutoff);
}
