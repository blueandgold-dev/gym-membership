package com.example.gymmembership.audit.envers;

import com.example.gymmembership.membership.Membership;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipRevisionService {

    private final EntityManager entityManager;

    public MembershipRevisionService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<Number> getRevisionNumbers(Long membershipId) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        return auditReader.getRevisions(Membership.class, membershipId);
    }

    @Transactional(readOnly = true)
    public List<MembershipRevisionDto> getHistory(Long membershipId) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        return auditReader.getRevisions(Membership.class, membershipId)
                .stream()
                .map(revision -> {
                    Membership membership = auditReader.find(
                            Membership.class,
                            membershipId,
                            revision
                    );

                    return new MembershipRevisionDto(
                            revision,
                            membership.getStatus(),
                            membership.getStartDate(),
                            membership.getEndDate()
                    );
                })
                .toList();
    }
}
