package com.example.gymmembership.architecture.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    public void sendRenewalReceipt(Long memberId, Long membershipId, LocalDate newEndDate) {
        log.info(
                "Sending renewal receipt. memberId={}, membershipId={}, newEndDate={}",
                memberId,
                membershipId,
                newEndDate
        );
    }
}
