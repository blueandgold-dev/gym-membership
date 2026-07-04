package com.example.gymmembership.member;

import com.example.gymmembership.error.DuplicateMemberEmailException;
import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.member.dto.MemberListItem;
import com.example.gymmembership.member.dto.MemberResponse;
import com.example.gymmembership.member.dto.UpdateMemberRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

@Service
public class MemberService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "firstName", "lastName", "email");

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public MemberResponse registerMember(
            String firstName,
            String lastName,
            String email,
            LocalDate birthDate) {

        EmailAddress emailAddress = new EmailAddress(email);

        if (memberRepository.existsByEmail(emailAddress)) {
            throw new DuplicateMemberEmailException(emailAddress.value());
        }

        Member member = new Member(firstName, lastName, emailAddress, birthDate);

        try {
            return toResponse(memberRepository.save(member));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateMemberEmailException(emailAddress.value(), ex);
        }
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(Long memberId) {
        return toResponse(requireMember(memberId));
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberByEmail(String email) {
        EmailAddress emailAddress = new EmailAddress(email);
        Member member = memberRepository.findByEmail(emailAddress)
                .orElseThrow(() -> new MemberNotFoundException(emailAddress.value()));
        return toResponse(member);
    }

    @Transactional
    public MemberResponse updateMember(Long memberId, UpdateMemberRequest request) {
        Member member = requireMember(memberId);
        member.changeName(request.firstName(), request.lastName());
        member.changeEmail(new EmailAddress(request.email()));
        return toResponse(member);
    }

    @Transactional
    public void deactivateMember(Long memberId) {
        requireMember(memberId).deactivate();
    }

    @Transactional
    public int deactivateMembers(Collection<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return 0;
        }
        return memberRepository.deactivateMembers(memberIds);
    }

    @Transactional(readOnly = true)
    public boolean memberExists(Long memberId) {
        return memberRepository.existsById(memberId);
    }

    @Transactional(readOnly = true)
    public Page<MemberListItem> listMembers(
            int page,
            int size,
            String sortField,
            String direction) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                memberSort(sortField, direction)
        );

        return memberRepository.findByActiveTrue(pageable)
                .map(MemberService::toListItem);
    }

    private Member requireMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    private static Sort memberSort(String field, String direction) {
        String sortField = field == null || field.isBlank() ? "lastName" : field;

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new IllegalArgumentException("Unsupported sort field: " + sortField);
        }

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort primary = Sort.by(sortDirection, sortField);

        if ("id".equals(sortField)) {
            return primary;
        }

        return primary.and(Sort.by("id").ascending());
    }

    private static MemberListItem toListItem(Member member) {
        return new MemberListItem(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail().value()
        );
    }

    private static MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail().value(),
                member.getBirthDate(),
                member.isActive()
        );
    }
}
