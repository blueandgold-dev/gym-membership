package com.example.gymmembership.architecture.service;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MembershipReadRepositoryImpl implements MembershipReadRepository {

    private final EntityManager entityManager;

    public MembershipReadRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<MembershipRow> findRowsByStatus(MembershipStatus status, Pageable pageable) {
        String jpql = """
                select new com.example.gymmembership.architecture.service.MembershipRow(
                    m.id,
                    concat(member.firstName, ' ', member.lastName),
                    plan.name,
                    m.status,
                    m.startDate,
                    m.endDate
                )
                  from Membership m
                  join m.member member
                  join m.plan plan
                 where (:status is null or m.status = :status)
                 order by m.startDate desc,
                          m.id desc
                """;

        TypedQuery<MembershipRow> query = entityManager.createQuery(jpql, MembershipRow.class)
                .setParameter("status", status)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize());

        List<MembershipRow> rows = query.getResultList();

        Long total = entityManager.createQuery("""
                        select count(m)
                          from Membership m
                         where (:status is null or m.status = :status)
                        """, Long.class)
                .setParameter("status", status)
                .getSingleResult();

        return new PageImpl<>(rows, pageable, total);
    }

    public void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    public Membership lockMembership(Long membershipId) {
        return entityManager.find(
                Membership.class,
                membershipId,
                jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
        );
    }
}
