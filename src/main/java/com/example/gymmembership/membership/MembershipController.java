package com.example.gymmembership.membership;

import com.example.gymmembership.membership.dto.MembershipHistoryItem;
import com.example.gymmembership.membership.dto.MembershipResponse;
import com.example.gymmembership.membership.dto.RegisterMembershipRequest;
import com.example.gymmembership.payment.dto.RecordPaymentRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Currency;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipResponse registerInPlan(
            @Valid @RequestBody RegisterMembershipRequest request) {

        return membershipService.registerInPlan(
                request.memberId(),
                request.planId(),
                request.startDate()
        );
    }

    @PostMapping("/{membershipId}/payments")
    public MembershipResponse recordPayment(
            @PathVariable Long membershipId,
            @Valid @RequestBody RecordPaymentRequest request) {

        if (!membershipId.equals(request.membershipId())) {
            throw new IllegalArgumentException("Membership ID does not match request body");
        }

        return membershipService.recordPayment(
                membershipId,
                request.amount(),
                Currency.getInstance(request.currency())
        );
    }

    @GetMapping("/members/{memberId}/history")
    public Slice<MembershipHistoryItem> history(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return membershipService.getMembershipHistory(memberId, page, size);
    }
}
