package com.example.gymmembership.capstone.expiration;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CapstoneMembershipExpirationJob {

    private final CapstoneMembershipExpirationService expirationService;

    public CapstoneMembershipExpirationJob(CapstoneMembershipExpirationService expirationService) {
        this.expirationService = expirationService;
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void expireMemberships() {
        expirationService.expireEligibleMemberships(LocalDate.now(), 100);
    }
}
