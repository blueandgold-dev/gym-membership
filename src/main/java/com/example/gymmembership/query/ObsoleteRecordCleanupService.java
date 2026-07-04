package com.example.gymmembership.query;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ObsoleteRecordCleanupService {

    private final LoginSessionRepository loginSessionRepository;

    public ObsoleteRecordCleanupService(LoginSessionRepository loginSessionRepository) {
        this.loginSessionRepository = loginSessionRepository;
    }

    @Transactional
    public int cleanExpiredSessions(Instant cutoff) {
        return loginSessionRepository.deleteExpiredSessions(cutoff);
    }
}
