package com.example.gymmembership.transaction;

import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntityLifecycleService {

    private final MemberRepository memberRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public EntityLifecycleService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public EntityLifecycleState createTransientState() {
        Member member = new Member("Anna", "Santos", new EmailAddress("anna@example.com"), null);
        return entityManager.contains(member)
                ? EntityLifecycleState.MANAGED
                : EntityLifecycleState.TRANSIENT;
    }

    @Transactional(readOnly = true)
    public boolean isManaged(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        return entityManager.contains(member);
    }

    @Transactional
    public EntityLifecycleState removeAndReport(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        memberRepository.delete(member);
        return EntityLifecycleState.REMOVED;
    }

    @Transactional
    public Member detachMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        entityManager.detach(member);
        return member;
    }
}
