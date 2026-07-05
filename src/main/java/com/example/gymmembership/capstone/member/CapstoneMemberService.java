package com.example.gymmembership.capstone.member;

import com.example.gymmembership.error.DuplicateMemberEmailException;
import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CapstoneMemberService {

    private final MemberRepository memberRepository;

    public CapstoneMemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public CapstoneMemberDto register(RegisterCapstoneMemberRequest request) {
        EmailAddress email = new EmailAddress(request.email());
        if (memberRepository.existsByEmailAndDeletedFalse(email)) {
            throw new DuplicateMemberEmailException("A member with this email already exists.");
        }

        try {
            Member member = new Member(request.firstName(), request.lastName(), email, null);
            memberRepository.saveAndFlush(member);
            return CapstoneMemberDto.from(member);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateMemberEmailException("A member with this email already exists.");
        }
    }
}
