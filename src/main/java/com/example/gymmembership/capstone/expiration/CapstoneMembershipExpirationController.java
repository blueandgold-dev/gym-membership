package com.example.gymmembership.capstone.expiration;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/capstone/admin/memberships")
public class CapstoneMembershipExpirationController {

    private final CapstoneMembershipExpirationService expirationService;

    public CapstoneMembershipExpirationController(CapstoneMembershipExpirationService expirationService) {
        this.expirationService = expirationService;
    }

    @Operation(summary = "Run automatic membership expiration manually")
    @PostMapping("/expire")
    public ExpirationJobResult expireNow(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today,
            @RequestParam(defaultValue = "100") int batchSize) {
        return expirationService.expireEligibleMemberships(today, batchSize);
    }
}
