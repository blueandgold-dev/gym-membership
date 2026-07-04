package com.example.gymmembership.membership.querydsl;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.QMembership;
import com.example.gymmembership.membership.search.MembershipSearchCriteria;
import com.example.gymmembership.membership.search.MembershipSearchResult;
import com.example.gymmembership.plan.MembershipPlan;
import com.querydsl.core.types.dsl.BooleanExpression;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuerydslMembershipSearchService {

    private final MembershipRepository membershipRepository;

    public QuerydslMembershipSearchService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public Page<MembershipSearchResult> search(MembershipSearchCriteria criteria, int page, int size) {
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(
                page,
                safeSize,
                Sort.by("startDate").descending().and(Sort.by("id").descending())
        );

        return membershipRepository
                .findAll(buildPredicate(criteria), pageable)
                .map(this::toResult);
    }

    public BooleanExpression currentMemberships() {
        QMembership membership = QMembership.membership;
        return membership.status.eq(MembershipStatus.ACTIVE)
                .or(membership.status.eq(MembershipStatus.PENDING));
    }

    private BooleanExpression buildPredicate(MembershipSearchCriteria criteria) {
        QMembership membership = QMembership.membership;
        BooleanExpression predicate = membership.isNotNull();

        if (criteria.memberId() != null) {
            predicate = predicate.and(membership.member.id.eq(criteria.memberId()));
        }
        if (criteria.planId() != null) {
            predicate = predicate.and(membership.plan.id.eq(criteria.planId()));
        }
        if (criteria.status() != null) {
            predicate = predicate.and(membership.status.eq(criteria.status()));
        }
        if (criteria.startFrom() != null) {
            predicate = predicate.and(membership.startDate.goe(criteria.startFrom()));
        }
        if (criteria.startTo() != null) {
            predicate = predicate.and(membership.startDate.loe(criteria.startTo()));
        }

        return predicate;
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
