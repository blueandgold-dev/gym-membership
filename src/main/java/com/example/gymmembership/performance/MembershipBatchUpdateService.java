package com.example.gymmembership.performance;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipBatchUpdateService {

    private static final int BATCH_SIZE = 50;

    private final MembershipRepository membershipRepository;
    private final EntityManager entityManager;

    public MembershipBatchUpdateService(
            MembershipRepository membershipRepository,
            EntityManager entityManager) {
        this.membershipRepository = membershipRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public void expireMemberships(List<Long> membershipIds) {
        for (int i = 0; i < membershipIds.size(); i++) {
            Membership membership = membershipRepository.findById(membershipIds.get(i))
                    .orElseThrow();

            membership.changeStatusTo(com.example.gymmembership.membership.MembershipStatus.EXPIRED);

            if ((i + 1) % BATCH_SIZE == 0) {
                entityManager.flush();
                entityManager.clear();
            }
        }

        entityManager.flush();
        entityManager.clear();
    }
}
