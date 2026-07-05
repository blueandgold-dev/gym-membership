package com.example.gymmembership.performance;

import com.example.gymmembership.imports.MemberImportRow;
import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
public class MemberBatchImportService {

    private static final int BATCH_SIZE = 50;

    private final EntityManager entityManager;

    public MemberBatchImportService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public Duration importMembers(List<MemberImportRow> rows) {
        long start = System.nanoTime();

        for (int i = 0; i < rows.size(); i++) {
            MemberImportRow row = rows.get(i);
            Member member = new Member(
                    row.firstName(),
                    row.lastName(),
                    new EmailAddress(row.email())
            );

            entityManager.persist(member);

            if ((i + 1) % BATCH_SIZE == 0) {
                entityManager.flush();
                entityManager.clear();
            }
        }

        entityManager.flush();
        entityManager.clear();

        return Duration.ofNanos(System.nanoTime() - start);
    }
}
