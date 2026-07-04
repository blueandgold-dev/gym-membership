package com.example.gymmembership.member;

import com.example.gymmembership.member.dto.MemberListItem;
import com.example.gymmembership.member.dto.MemberResponse;
import com.example.gymmembership.member.dto.RegisterMemberRequest;
import com.example.gymmembership.member.dto.UpdateMemberRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse registerMember(
            @Valid @RequestBody RegisterMemberRequest request) {

        return memberService.registerMember(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.birthDate()
        );
    }

    @GetMapping("/{memberId}")
    public MemberResponse getMember(@PathVariable Long memberId) {
        return memberService.getMember(memberId);
    }

    @PutMapping("/{memberId}")
    public MemberResponse updateMember(
            @PathVariable Long memberId,
            @Valid @RequestBody UpdateMemberRequest request) {

        return memberService.updateMember(memberId, request);
    }

    @PostMapping("/{memberId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateMember(@PathVariable Long memberId) {
        memberService.deactivateMember(memberId);
    }

    @GetMapping
    public Page<MemberListItem> listMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastName") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        return memberService.listMembers(page, size, sort, direction);
    }
}
