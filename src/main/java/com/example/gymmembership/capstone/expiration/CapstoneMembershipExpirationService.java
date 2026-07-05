package com.example.gymmembership.capstone.expiration;

import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.history.MembershipStatusHistory;
import com.example.gymmembership.membership.history.MembershipStatusHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class CapstoneMembershipExpirationService {

    private static final Logger log = LoggerFactory.getLogger(CapstoneMembershipExpirationService.class);

    private final MembershipRepository membershipRepository;
    private final MembershipStatusHistoryRepository statusHistoryRepository;

    public CapstoneMembershipExpirationService(
            MembershipRepository membershipRepository,
            MembershipStatusHistoryRepository statusHistoryRepository) {
        this.membershipRepository = membershipRepository;
        this.statusHistoryRepository = statusHistoryRepository;
    }

    public ExpirationJobResult expireEligibleMemberships(LocalDate today, int batchSize) {
        int totalExpired = 0;
        int totalSkipped = 0;

        while (true) {
            Slice<Long> ids = membershipRepository.findIdsEligibleForExpiration(
                    MembershipStatus.ACTIVE,
                    today,
                    PageRequest.of(0, batchSize)
            );

            if (ids.isEmpty()) {
                break;
            }

            ExpirationBatchResult result = expireBatch(ids.getContent(), today);
            totalExpired += result.expiredCount();
            totalSkipped += result.skippedCount();

            if (!ids.hasNext()) {
                break;
            }
        }

        ExpirationJobResult result = new ExpirationJobResult(totalExpired, totalSkipped, Instant.now());
        log.info("Membership expiration completed. expired={}, skipped={}", totalExpired, totalSkipped);
        return result;
    }

    @Transactional
    public ExpirationBatchResult expireBatch(List<Long> membershipIds, LocalDate today) {
        int expired = 0;
        int skipped = 0;

        for (Long membershipId : membershipIds) {
            int updated = membershipRepository.expireIfStillEligible(
                    membershipId,
                    MembershipStatus.ACTIVE,
                    MembershipStatus.EXPIRED,
                    today
            );

            if (updated == 1) {
                expired++;
                statusHistoryRepository.save(new MembershipStatusHistory(
                        membershipRepository.getReferenceById(membershipId),
                        MembershipStatus.ACTIVE,
                        MembershipStatus.EXPIRED,
                        "Expired automatically",
                        "system"
                ));
            } else {
                skipped++;
            }
        }

        return new ExpirationBatchResult(expired, skipped);
    }
}
