package com.example.gymmembership.membership.search;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

public final class MembershipSpecifications {

    private MembershipSpecifications() {
    }

    public static Specification<Membership> search(MembershipSearchCriteria criteria) {
        return Specification
                .where(belongsToMember(criteria.memberId()))
                .and(belongsToPlan(criteria.planId()))
                .and(hasStatus(criteria.status()))
                .and(startsOnOrAfter(criteria.startFrom()))
                .and(startsOnOrBefore(criteria.startTo()));
    }

    public static Specification<Membership> searchWithPredicateList(MembershipSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.memberId() != null) {
                predicates.add(cb.equal(root.get("member").get("id"), criteria.memberId()));
            }
            if (criteria.planId() != null) {
                predicates.add(cb.equal(root.get("plan").get("id"), criteria.planId()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status()));
            }
            if (criteria.startFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), criteria.startFrom()));
            }
            if (criteria.startTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), criteria.startTo()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Specification<Membership> hasStatus(MembershipStatus status) {
        return (root, query, cb) -> status == null
                ? cb.conjunction()
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Membership> belongsToMember(Long memberId) {
        return (root, query, cb) -> memberId == null
                ? cb.conjunction()
                : cb.equal(root.get("member").get("id"), memberId);
    }

    public static Specification<Membership> belongsToPlan(Long planId) {
        return (root, query, cb) -> planId == null
                ? cb.conjunction()
                : cb.equal(root.get("plan").get("id"), planId);
    }

    public static Specification<Membership> startsOnOrAfter(LocalDate fromDate) {
        return (root, query, cb) -> fromDate == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("startDate"), fromDate);
    }

    public static Specification<Membership> startsOnOrBefore(LocalDate toDate) {
        return (root, query, cb) -> toDate == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("startDate"), toDate);
    }

    public static Specification<Membership> currentOrPending() {
        return hasStatus(MembershipStatus.ACTIVE)
                .or(hasStatus(MembershipStatus.PENDING));
    }

    public static Specification<Membership> notCancelled() {
        return Specification.not(hasStatus(MembershipStatus.CANCELLED));
    }
}
