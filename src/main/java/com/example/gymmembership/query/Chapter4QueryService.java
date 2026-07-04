package com.example.gymmembership.query;

import com.example.gymmembership.error.MemberNotFoundException;
import com.example.gymmembership.error.MembershipNotFoundException;
import com.example.gymmembership.member.EmailAddress;
import com.example.gymmembership.member.Member;
import com.example.gymmembership.member.MemberRepository;
import com.example.gymmembership.member.dto.MemberResponse;
import com.example.gymmembership.member.projection.MemberNameView;
import com.example.gymmembership.member.projection.MemberSummary;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipMapper;
import com.example.gymmembership.membership.MembershipRepository;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.dto.MembershipDetailDto;
import com.example.gymmembership.membership.projection.MembershipDetailView;
import com.example.gymmembership.membership.projection.MembershipSummary;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.PaymentRepository;
import com.example.gymmembership.payment.PaymentStatus;
import com.example.gymmembership.payment.projection.MemberPaymentSummary;
import com.example.gymmembership.payment.projection.PaymentSummary;
import com.example.gymmembership.plan.projection.PlanMembershipSummary;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Service
public class Chapter4QueryService {

    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final MembershipMapper membershipMapper;

    public Chapter4QueryService(
            MemberRepository memberRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            MembershipMapper membershipMapper) {

        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.membershipMapper = membershipMapper;
    }

    @Transactional(readOnly = true)
    public MemberResponse findMemberByEmail(String email) {
        EmailAddress emailAddress = new EmailAddress(email);
        Member member = memberRepository.findByEmail(emailAddress)
                .orElseThrow(() -> new MemberNotFoundException(emailAddress.value()));
        return toMemberResponse(member);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> searchMembersByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(keyword, keyword)
                .stream()
                .map(Chapter4QueryService::toMemberResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> searchMembersByExample(
            String firstName,
            String lastName,
            String email,
            Boolean active) {

        EmailAddress emailAddress = email == null || email.isBlank()
                ? null
                : new EmailAddress(email);

        Member probe = Member.searchProbe(firstName, lastName, emailAddress, active);

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withIgnorePaths("id", "memberships", "profile", "homeAddress", "birthDate")
                .withMatcher("firstName", match -> match.contains())
                .withMatcher("lastName", match -> match.startsWith())
                .withMatcher("email", match -> match.exact());

        Example<Member> example = Example.of(probe, matcher);

        Sort sort = Sort.by("lastName").ascending()
                .and(Sort.by("firstName").ascending())
                .and(Sort.by("id").ascending());

        return memberRepository.findAll(example, sort)
                .stream()
                .map(Chapter4QueryService::toMemberResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<Member> searchMembersNative(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return memberRepository.searchActiveMembersNative(keyword, pageable);
    }

    @Transactional(readOnly = true)
    public List<MemberNameView> activeMemberNames() {
        return memberRepository.findByActiveTrueOrderByLastNameAscFirstNameAscIdAsc();
    }

    @Transactional(readOnly = true)
    public List<MemberSummary> activeMemberSummaries() {
        return memberRepository.findActiveMemberSummaries();
    }

    @Transactional(readOnly = true)
    public List<MembershipSummary> membershipSummaries() {
        return membershipRepository.findMembershipSummaries();
    }

    @Transactional(readOnly = true)
    public MembershipDetailDto membershipDetails(Long membershipId) {
        Membership membership = membershipRepository.findMembershipDetails(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        return membershipMapper.toDetailDto(membership);
    }

    @Transactional(readOnly = true)
    public MembershipDetailView projectedMembershipDetails(Long membershipId) {
        return membershipRepository.findProjectedById(membershipId)
                .orElseThrow(() -> new MembershipNotFoundException(membershipId));
    }

    @Transactional(readOnly = true)
    public List<Membership> membershipsExpiringSoon(int days) {
        LocalDate today = LocalDate.now();
        return membershipRepository.findByEndDateBetweenAndStatus(
                today,
                today.plusDays(Math.max(days, 1)),
                MembershipStatus.ACTIVE,
                Sort.by("endDate").ascending().and(Sort.by("id").ascending())
        );
    }

    @Transactional(readOnly = true)
    public List<Membership> membershipsByStatuses(Collection<MembershipStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return List.of();
        }
        return membershipRepository.findByStatusIn(statuses);
    }

    @Transactional(readOnly = true)
    public boolean hasActiveMembershipToday(Long memberId) {
        LocalDate today = LocalDate.now();
        return membershipRepository
                .existsByMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        memberId,
                        MembershipStatus.ACTIVE,
                        today,
                        today
                );
    }

    @Transactional(readOnly = true)
    public List<PlanMembershipSummary> membershipsByPlan() {
        return membershipRepository.countMembershipsByPlan();
    }

    @Transactional(readOnly = true)
    public PaymentSummary completedPaymentSummary() {
        return paymentRepository.summarizePaymentsByStatus(PaymentStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public List<MemberPaymentSummary> membersWithPaymentsAtLeast(BigDecimal minimumAmount) {
        return paymentRepository.findMembersWithTotalPaymentsAtLeast(
                PaymentStatus.COMPLETED,
                minimumAmount == null ? BigDecimal.ZERO : minimumAmount
        );
    }

    @Transactional(readOnly = true)
    public List<Payment> recentCompletedPayments() {
        return paymentRepository.findTop5ByStatusOrderByPaidAtDesc(PaymentStatus.COMPLETED);
    }

    @Transactional
    public int expireOldMemberships(LocalDate today) {
        return membershipRepository.markExpiredMemberships(
                MembershipStatus.ACTIVE,
                MembershipStatus.EXPIRED,
                today == null ? LocalDate.now() : today
        );
    }

    private static MemberResponse toMemberResponse(Member member) {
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
