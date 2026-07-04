package com.example.gymmembership.membership.search;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.plan.MembershipPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipSearchService {

    private final MembershipRepository membershipRepository;

    public MembershipSearchService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public Page<MembershipSearchResult> search(MembershipSearchCriteria criteria, int page, int size) {
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, defaultSort());
        Specification<Membership> specification = MembershipSpecifications.search(criteria);

        return membershipRepository.findAll(specification, pageable)
                .map(this::toResult);
    }

    private Sort defaultSort() {
        return Sort.by("startDate").descending()
                .and(Sort.by("id").descending());
    }

    private MembershipSearchResult toResult(Membership membership) {
        Member member = membership.getMember();
        MembershipPlan plan = membership.getPlan();
        return new MembershipSearchResult(
                membership.getId(),
                member.getFirstName() + " " + member.getLastName(),
                plan.getName(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }
}
