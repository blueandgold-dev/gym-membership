package com.example.gymmembership.report;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingReadService reportingReadService;
    private final PostgresMembershipReportRepository postgresReportRepository;

    public ReportingController(
            ReportingReadService reportingReadService,
            PostgresMembershipReportRepository postgresReportRepository) {
        this.reportingReadService = reportingReadService;
        this.postgresReportRepository = postgresReportRepository;
    }

    @GetMapping("/dashboard")
    public DashboardReadModel dashboard() {
        return reportingReadService.dashboard();
    }

    @GetMapping("/memberships/active")
    public Page<MembershipSummaryReadModel> activeMemberships(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return reportingReadService.activeMemberships(page, size);
    }

    @GetMapping("/members/{memberId}/memberships")
    public List<MembershipSummaryReadModel> memberHistory(@PathVariable Long memberId) {
        return reportingReadService.memberHistory(memberId);
    }

    @GetMapping("/plans/active-memberships")
    public List<PlanMembershipSummaryView> activeMembershipsByPlan() {
        return postgresReportRepository.summarizeActiveMembershipsByPlan();
    }

    @GetMapping("/payments/running-totals")
    public List<MembershipPaymentRunningTotalView> paymentRunningTotals() {
        return postgresReportRepository.findPaymentRunningTotals();
    }
}
