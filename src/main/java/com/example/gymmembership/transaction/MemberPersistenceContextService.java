package com.example.gymmembership.transaction;

import com.example.gymmembership.error.DuplicateMemberEmailException;
import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.imports.MemberImportRow;
import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberPersistenceContextService {

    private static final int BATCH_SIZE = 50;

    private final MemberRepository memberRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public MemberPersistenceContextService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member createTransientMember(String firstName, String lastName, String email) {
        return new Member(firstName, lastName, new EmailAddress(email), null);
    }

    @Transactional
    public Member saveMember(String firstName, String lastName, String email) {
        Member member = createTransientMember(firstName, lastName, email);
        return memberRepository.save(member);
    }

    @Transactional
    public Member saveAndFlushMember(String firstName, String lastName, String email) {
        Member member = createTransientMember(firstName, lastName, email);
        try {
            return memberRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateMemberEmailException(email, ex);
        }
    }

    @Transactional
    public void updateManagedMember(Long memberId, String firstName, String lastName, String email) {
        Member member = requireMember(memberId);
        member.changeName(firstName, lastName);
        member.changeEmail(new EmailAddress(email));
    }

    @Transactional
    public void updateDetachedMemberSafely(Long memberId, UpdateMemberWithVersionRequest request) {
        Member member = requireMember(memberId);
        if (request.version() != null && member.getVersion() != null && !member.getVersion().equals(request.version())) {
            throw new IllegalStateException("Member was updated by another transaction");
        }
        member.changeName(request.firstName(), request.lastName());
        member.changeEmail(new EmailAddress(request.email()));
    }

    @Transactional
    public Member mergeDetachedMember(Member detachedMember) {
        Member managedMember = entityManager.merge(detachedMember);
        return managedMember;
    }

    @Transactional
    public void importMembers(List<MemberImportRow> rows) {
        for (int i = 0; i < rows.size(); i++) {
            MemberImportRow row = rows.get(i);
            validate(row);
            Member member = new Member(
                    row.firstName(),
                    row.lastName(),
                    new EmailAddress(row.email()),
                    null
            );
            entityManager.persist(member);
            if ((i + 1) % BATCH_SIZE == 0) {
                flushAndClear();
            }
        }
        flushAndClear();
    }

    @Transactional
    public void saveThenValidateEarly(Member member) {
        memberRepository.save(member);
        entityManager.flush();
    }

    @Transactional(readOnly = true)
    public Member requireMemberReadOnly(Long memberId) {
        return requireMember(memberId);
    }

    private Member requireMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    private static void validate(MemberImportRow row) {
        if (row.email() == null || row.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
