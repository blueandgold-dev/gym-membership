package com.example.gymmembership.membership.search;

import com.example.gymmembership.membership.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/membership-search")
public class MembershipSearchController {

    private final MembershipSearchService membershipSearchService;

    public MembershipSearchController(MembershipSearchService membershipSearchService) {
        this.membershipSearchService = membershipSearchService;
    }

    @GetMapping
    public Page<MembershipSearchResult> search(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) MembershipStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return membershipSearchService.search(
                new MembershipSearchCriteria(memberId, planId, status, startFrom, startTo),
                page,
                size
        );
    }
}
