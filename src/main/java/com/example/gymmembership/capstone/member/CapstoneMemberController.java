package com.example.gymmembership.capstone.member;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/capstone/members")
public class CapstoneMemberController {

    private final CapstoneMemberService memberService;

    public CapstoneMemberController(CapstoneMemberService memberService) {
        this.memberService = memberService;
    }

    @Operation(summary = "Register a new member")
    @PostMapping
    public ResponseEntity<CapstoneMemberDto> register(@Valid @RequestBody RegisterCapstoneMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.register(request));
    }
}
