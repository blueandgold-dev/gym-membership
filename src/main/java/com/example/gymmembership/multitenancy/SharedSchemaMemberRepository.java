package com.example.gymmembership.multitenancy;

import com.example.gymmembership.member.Member;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SharedSchemaMemberRepository extends Repository<Member, Long> {

    Optional<Member> findByIdAndDeletedFalse(Long id);

    @Query("""
            select new com.example.gymmembership.multitenancy.SharedSchemaMemberRow(
                m.id,
                concat(m.firstName, ' ', m.lastName),
                cast(m.email as string)
            )
            from Member m
            where m.deleted = false
            order by m.lastName, m.firstName, m.id
            """)
    List<SharedSchemaMemberRow> findRowsForCurrentSchemaExample();

    @Query(value = """
            select
                id,
                first_name || ' ' || last_name as full_name,
                email
            from member
            where tenant_id = :tenantId
              and deleted = false
            order by last_name, first_name, id
            """, nativeQuery = true)
    List<Object[]> findRowsByTenantId(@Param("tenantId") Long tenantId);
}
