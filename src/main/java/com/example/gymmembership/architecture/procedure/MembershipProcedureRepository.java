package com.example.gymmembership.architecture.procedure;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class MembershipProcedureRepository {

    private final EntityManager entityManager;

    public MembershipProcedureRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public MembershipSummaryDto calculateMemberSummary(Long memberId) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery(
                "calculate_member_summary"
        );

        query.registerStoredProcedureParameter("p_member_id", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("p_active_count", Integer.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("p_total_paid", BigDecimal.class, ParameterMode.OUT);

        query.setParameter("p_member_id", memberId);
        query.execute();

        Integer activeCount = (Integer) query.getOutputParameterValue("p_active_count");
        BigDecimal totalPaid = (BigDecimal) query.getOutputParameterValue("p_total_paid");

        return new MembershipSummaryDto(activeCount, totalPaid);
    }

    @SuppressWarnings("unchecked")
    public List<MembershipRevenueRow> membershipRevenueReport() {
        List<Object[]> rows = entityManager
                .createNativeQuery("select * from membership_revenue_report()")
                .getResultList();

        return rows.stream()
                .map(row -> new MembershipRevenueRow(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        (BigDecimal) row[2]
                ))
                .toList();
    }
}
