package com.example.gymmembership.member;

import com.example.gymmembership.member.projection.MemberListView;
import com.example.gymmembership.member.projection.MemberNameView;
import com.example.gymmembership.member.projection.MemberSummary;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.example.gymmembership.report.MemberSearchResultView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(EmailAddress email);

    Optional<Member> findByEmail(EmailAddress email);

    Optional<Member> findByIdAndDeletedFalse(Long id);

    Optional<Member> findByIdAndDeletedTrue(Long id);

    boolean existsByEmailAndDeletedFalse(EmailAddress email);

    List<Member> findByActiveTrue();

    List<MemberNameView> findByActiveTrueOrderByLastNameAscFirstNameAscIdAsc();

    Page<Member> findByActiveTrue(Pageable pageable);

    Page<MemberListView> findProjectedByActiveTrue(Pageable pageable);

    List<Member> findByActiveFalse();

    List<Member> findByLastNameContaining(String lastName);

    List<Member> findByLastNameStartingWith(String prefix);

    List<Member> findByLastNameEndingWith(String suffix);

    List<Member> findByLastNameContainingIgnoreCase(String lastName);

    List<Member> findByLastNameContainingIgnoreCase(String lastName, Sort sort);

    List<Member> findByFirstNameContainingIgnoreCase(String firstName);

    List<Member> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName,
            String lastName
    );

    long countByActiveTrue();

    @Query("""
            select m
              from Member m
             where m.active = true
               and m.deleted = false
               and (
                    lower(m.firstName) like lower(concat('%', :keyword, '%'))
                 or lower(m.lastName) like lower(concat('%', :keyword, '%'))
               )
             order by m.lastName asc,
                      m.firstName asc,
                      m.id asc
            """)
    List<Member> searchActiveMembers(@Param("keyword") String keyword);

    @Query("""
            select new com.example.gymmembership.member.projection.MemberSummary(
                m.id,
                concat(m.firstName, ' ', m.lastName),
                m.email
            )
              from Member m
             where m.active = true
               and m.deleted = false
             order by m.lastName asc,
                      m.firstName asc,
                      m.id asc
            """)
    List<MemberSummary> findActiveMemberSummaries();

    @Query(
            value = """
                    select *
                      from member
                     where active = true
                       and deleted = false
                       and lower(last_name) like lower('%' || :keyword || '%')
                     order by last_name asc,
                              first_name asc,
                              id asc
                    """,
            countQuery = """
                    select count(*)
                      from member
                     where active = true
                       and deleted = false
                       and lower(last_name) like lower('%' || :keyword || '%')
                    """,
            nativeQuery = true
    )
    Page<Member> searchActiveMembersNative(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query(
            value = """
                    select *
                      from member
                     where lower(first_name || ' ' || last_name) like lower('%' || :keyword || '%')
                     order by last_name,
                              first_name,
                              id
                    """,
            nativeQuery = true
    )
    List<Member> searchByFullNameNative(@Param("keyword") String keyword);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Member m
               set m.active = false
             where m.id in :memberIds
               and m.active = true
            """)
    int deactivateMembers(@Param("memberIds") Collection<Long> memberIds);

    @Override
    <S extends Member> List<S> findAll(Example<S> example, Sort sort);


    @Query(
            value = """
                    select
                        id as id,
                        first_name as firstName,
                        last_name as lastName,
                        email as email,
                        ts_rank(
                            to_tsvector(
                                'english',
                                first_name || ' ' ||
                                last_name || ' ' ||
                                coalesce(notes, '')
                            ),
                            plainto_tsquery('english', :keyword)
                        ) as rank
                      from member
                     where to_tsvector(
                               'english',
                               first_name || ' ' ||
                               last_name || ' ' ||
                               coalesce(notes, '')
                           )
                           @@ plainto_tsquery('english', :keyword)
                     order by rank desc,
                              last_name asc,
                              first_name asc,
                              id asc
                    """,
            nativeQuery = true
    )
    List<MemberSearchResultView> searchMembersWithRank(@Param("keyword") String keyword);
}
