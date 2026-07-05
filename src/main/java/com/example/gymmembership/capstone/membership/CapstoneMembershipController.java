package com.example.gymmembership.capstone.membership;

import com.example.gymmembership.membership.MembershipStatus;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/capstone/memberships")
public class CapstoneMembershipController {

    private final CapstoneMembershipService membershipService;

    public CapstoneMembershipController(CapstoneMembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @Operation(summary = "Enroll a member in a plan")
    @PostMapping
    public ResponseEntity<CapstoneMembershipDto> enroll(@Valid @RequestBody EnrollMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membershipService.enroll(request));
    }

    @Operation(summary = "Search memberships")
    @GetMapping
    public Page<CapstoneMembershipRow> search(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) MembershipStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo,
            @PageableDefault(size = 20) Pageable pageable) {

        return membershipService.search(
                new CapstoneMembershipSearchCriteria(memberId, planId, status, startDateFrom, startDateTo),
                pageable
        );
    }

    @Operation(summary = "Renew a membership")
    @PostMapping("/{membershipId}/renew")
    public ResponseEntity<CapstoneMembershipDto> renew(
            @PathVariable Long membershipId,
            @Valid @RequestBody RenewMembershipRequest request) {
        return ResponseEntity.ok(membershipService.renew(membershipId, request));
    }

    @Operation(summary = "Suspend a membership")
    @PostMapping("/{membershipId}/suspend")
    public ResponseEntity<CapstoneMembershipDto> suspend(
            @PathVariable Long membershipId,
            @Valid @RequestBody SuspendMembershipRequest request) {
        return ResponseEntity.ok(membershipService.suspend(membershipId, request));
    }

    @Operation(summary = "Reactivate a membership")
    @PostMapping("/{membershipId}/reactivate")
    public ResponseEntity<CapstoneMembershipDto> reactivate(
            @PathVariable Long membershipId,
            @Valid @RequestBody ReactivateMembershipRequest request) {
        return ResponseEntity.ok(membershipService.reactivate(membershipId, request));
    }
}
