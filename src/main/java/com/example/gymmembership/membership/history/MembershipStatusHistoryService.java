package com.example.gymmembership.membership.history;

import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipStatusHistoryService {

    private final MembershipRepository membershipRepository;
    private final MembershipStatusHistoryRepository historyRepository;

    public MembershipStatusHistoryService(
            MembershipRepository membershipRepository,
            MembershipStatusHistoryRepository historyRepository) {
        this.membershipRepository = membershipRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public void changeStatus(
            Long membershipId,
            MembershipStatus newStatus,
            String reason,
            String staffUser) {

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        MembershipStatus oldStatus = membership.getStatus();
        membership.changeStatusTo(newStatus);

        historyRepository.save(new MembershipStatusHistory(
                membership,
                oldStatus,
                newStatus,
                reason,
                staffUser
        ));
    }

    @Transactional(readOnly = true)
    public List<MembershipStatusHistoryRow> getHistory(Long membershipId) {
        return historyRepository.findRowsByMembershipId(membershipId);
    }
}
