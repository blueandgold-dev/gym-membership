package com.example.gymmembership.capstone.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/capstone/dashboard")
public class CapstoneDashboardController {

    private final CapstoneDashboardService dashboardService;

    public CapstoneDashboardController(CapstoneDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Generate the management dashboard")
    @GetMapping("/management")
    public ManagementDashboardDto managementDashboard() {
        return dashboardService.getDashboard();
    }
}
