package com.example.gymmembership.performance;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MembershipPerformanceQueryService {

    private final MembershipRepository membershipRepository;

    public MembershipPerformanceQueryService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public List<Membership> activeMembershipsUsingEntityGraph() {
        return membershipRepository.findByStatusOrderByStartDateDescIdDesc(
                MembershipStatus.ACTIVE
        );
    }

    @Transactional(readOnly = true)
    public Page<MembershipRow> activeMembershipRows(int page, int size) {
        return membershipRepository.findRowsByStatusForPerformance(
                MembershipStatus.ACTIVE,
                PageRequest.of(page, size)
        );
    }

    @Transactional(readOnly = true)
    public Slice<Membership> activeMembershipSlice(int size) {
        return membershipRepository.findSliceByStatusOrderByStartDateDescIdDesc(
                MembershipStatus.ACTIVE,
                PageRequest.of(0, size)
        );
    }

    @Transactional(readOnly = true)
    public MembershipCursorPage nextActiveMembershipRows(
            MembershipCursor cursor,
            int size) {

        List<MembershipRow> rows = membershipRepository.findNextRowsByStatus(
                MembershipStatus.ACTIVE,
                cursor == null ? null : cursor.startDate(),
                cursor == null ? null : cursor.id(),
                PageRequest.of(0, size + 1)
        );

        boolean hasNext = rows.size() > size;
        List<MembershipRow> pageRows = hasNext ? rows.subList(0, size) : rows;

        MembershipCursor nextCursor = null;
        if (hasNext && !pageRows.isEmpty()) {
            MembershipRow last = pageRows.get(pageRows.size() - 1);
            nextCursor = new MembershipCursor(last.startDate(), last.id());
        }

        return new MembershipCursorPage(pageRows, nextCursor, hasNext);
    }

    @Transactional(readOnly = true)
    public Slice<Long> expiredActiveMembershipIds(LocalDate today, int size) {
        return membershipRepository.findExpiredActiveIds(
                MembershipStatus.ACTIVE,
                today,
                PageRequest.of(0, size)
        );
    }
}
