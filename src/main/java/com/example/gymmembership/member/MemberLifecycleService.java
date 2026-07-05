package com.example.gymmembership.member;

import com.example.gymmembership.error.DuplicateMemberEmailException;
import com.example.gymmembership.error.MemberNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberLifecycleService {

    private final MemberRepository memberRepository;

    public MemberLifecycleService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public void softDeleteMember(Long memberId, String staffUser) {
        Member member = memberRepository.findByIdAndDeletedFalse(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        member.softDelete(staffUser);
    }

    @Transactional
    public void restoreMember(Long memberId, String staffUser) {
        Member member = memberRepository.findByIdAndDeletedTrue(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        if (memberRepository.existsByEmailAndDeletedFalse(member.getEmail())) {
            throw new DuplicateMemberEmailException(
                    "This member cannot be restored because the email is already used by another active member"
            );
        }

        try {
            member.restore(staffUser);
            memberRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateMemberEmailException(
                    "This member cannot be restored because the email is already used by another active member",
                    ex
            );
        }
    }
}
