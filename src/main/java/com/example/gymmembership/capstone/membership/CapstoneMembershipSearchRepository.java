package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.member.Member;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.plan.MembershipPlan;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CapstoneMembershipSearchRepository {

    private final EntityManager entityManager;

    public CapstoneMembershipSearchRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Page<CapstoneMembershipRow> search(CapstoneMembershipSearchCriteria criteria, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<CapstoneMembershipRow> query = cb.createQuery(CapstoneMembershipRow.class);
        Root<Membership> membership = query.from(Membership.class);
        Join<Membership, Member> member = membership.join("member");
        Join<Membership, MembershipPlan> plan = membership.join("plan");

        List<Predicate> predicates = predicates(criteria, cb, membership, member, plan);

        query.select(cb.construct(
                CapstoneMembershipRow.class,
                membership.get("id"),
                member.get("id"),
                cb.concat(cb.concat(member.get("firstName"), " "), member.get("lastName")),
                plan.get("id"),
                plan.get("name"),
                membership.get("status"),
                membership.get("startDate"),
                membership.get("endDate")
        ));
        query.where(predicates.toArray(Predicate[]::new));
        query.orderBy(cb.desc(membership.get("startDate")), cb.desc(membership.get("id")));

        TypedQuery<CapstoneMembershipRow> typedQuery = entityManager.createQuery(query)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize());

        return new PageImpl<>(typedQuery.getResultList(), pageable, count(criteria));
    }

    private long count(CapstoneMembershipSearchCriteria criteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Membership> membership = query.from(Membership.class);
        Join<Membership, Member> member = membership.join("member");
        Join<Membership, MembershipPlan> plan = membership.join("plan");
        query.select(cb.count(membership));
        query.where(predicates(criteria, cb, membership, member, plan).toArray(Predicate[]::new));
        return entityManager.createQuery(query).getSingleResult();
    }

    private List<Predicate> predicates(
            CapstoneMembershipSearchCriteria criteria,
            CriteriaBuilder cb,
            Root<Membership> membership,
            Join<Membership, Member> member,
            Join<Membership, MembershipPlan> plan) {

        List<Predicate> predicates = new ArrayList<>();
        if (criteria.memberId() != null) {
            predicates.add(cb.equal(member.get("id"), criteria.memberId()));
        }
        if (criteria.planId() != null) {
            predicates.add(cb.equal(plan.get("id"), criteria.planId()));
        }
        if (criteria.status() != null) {
            predicates.add(cb.equal(membership.get("status"), criteria.status()));
        }
        if (criteria.startDateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(membership.get("startDate"), criteria.startDateFrom()));
        }
        if (criteria.startDateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(membership.get("startDate"), criteria.startDateTo()));
        }
        return predicates;
    }
}
