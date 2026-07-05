package com.example.gymmembership.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionalSelfInvocationExample {

    private final MembershipTransactionService membershipTransactionService;

    public TransactionalSelfInvocationExample(MembershipTransactionService membershipTransactionService) {
        this.membershipTransactionService = membershipTransactionService;
    }

    public void callThroughAnotherBean(Long memberId, Long planId, java.time.LocalDate startDate) {
        membershipTransactionService.persistNewMembership(memberId, planId, startDate);
    }

    @Transactional
    public void outerWorkflow() {
        // Put the transaction on the outer workflow when all steps must commit together.
    }
}
