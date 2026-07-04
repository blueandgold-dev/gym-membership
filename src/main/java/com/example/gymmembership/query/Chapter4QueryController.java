package com.example.gymmembership.query;

import com.example.gymmembership.member.dto.MemberResponse;
import com.example.gymmembership.member.projection.MemberNameView;
import com.example.gymmembership.member.projection.MemberSummary;
import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.membership.MembershipStatus;
import com.example.gymmembership.membership.dto.MembershipDetailDto;
import com.example.gymmembership.membership.projection.MembershipDetailView;
import com.example.gymmembership.membership.projection.MembershipSummary;
import com.example.gymmembership.payment.Payment;
import com.example.gymmembership.payment.projection.MemberPaymentSummary;
import com.example.gymmembership.payment.projection.PaymentSummary;
import com.example.gymmembership.plan.projection.PlanMembershipSummary;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/chapter-4")
public class Chapter4QueryController {

    private final Chapter4QueryService queryService;

    public Chapter4QueryController(Chapter4QueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/members/by-email")
    public MemberResponse findMemberByEmail(@RequestParam String email) {
        return queryService.findMemberByEmail(email);
    }

    @GetMapping("/members/search")
    public List<MemberResponse> searchMembers(@RequestParam String keyword) {
        return queryService.searchMembersByName(keyword);
    }

    @GetMapping("/members/example")
    public List<MemberResponse> searchMembersByExample(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean active) {

        return queryService.searchMembersByExample(firstName, lastName, email, active);
    }

    @GetMapping("/members/native")
    public Page<Member> searchMembersNative(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return queryService.searchMembersNative(keyword, page, size);
    }

    @GetMapping("/members/names")
    public List<MemberNameView> activeMemberNames() {
        return queryService.activeMemberNames();
    }

    @GetMapping("/members/summaries")
    public List<MemberSummary> activeMemberSummaries() {
        return queryService.activeMemberSummaries();
    }

    @GetMapping("/memberships/summaries")
    public List<MembershipSummary> membershipSummaries() {
        return queryService.membershipSummaries();
    }

    @GetMapping("/memberships/{membershipId}/details")
    public MembershipDetailDto membershipDetails(@PathVariable Long membershipId) {
        return queryService.membershipDetails(membershipId);
    }

    @GetMapping("/memberships/{membershipId}/projection")
    public MembershipDetailView projectedMembershipDetails(@PathVariable Long membershipId) {
        return queryService.projectedMembershipDetails(membershipId);
    }

    @GetMapping("/memberships/expiring-soon")
    public List<Membership> membershipsExpiringSoon(@RequestParam(defaultValue = "7") int days) {
        return queryService.membershipsExpiringSoon(days);
    }

    @GetMapping("/memberships/by-statuses")
    public List<Membership> membershipsByStatuses(@RequestParam Set<MembershipStatus> statuses) {
        return queryService.membershipsByStatuses(statuses);
    }

    @GetMapping("/members/{memberId}/active-today")
    public boolean hasActiveMembershipToday(@PathVariable Long memberId) {
        return queryService.hasActiveMembershipToday(memberId);
    }

    @GetMapping("/reports/memberships-by-plan")
    public List<PlanMembershipSummary> membershipsByPlan() {
        return queryService.membershipsByPlan();
    }

    @GetMapping("/reports/completed-payments")
    public PaymentSummary completedPaymentSummary() {
        return queryService.completedPaymentSummary();
    }

    @GetMapping("/reports/members-with-payments")
    public List<MemberPaymentSummary> membersWithPaymentsAtLeast(
            @RequestParam(defaultValue = "0") BigDecimal minimumAmount) {

        return queryService.membersWithPaymentsAtLeast(minimumAmount);
    }

    @GetMapping("/payments/recent")
    public List<Payment> recentCompletedPayments() {
        return queryService.recentCompletedPayments();
    }

    @PostMapping("/memberships/expire")
    public int expireOldMemberships(@RequestParam(required = false) LocalDate today) {
        return queryService.expireOldMemberships(today);
    }
}
