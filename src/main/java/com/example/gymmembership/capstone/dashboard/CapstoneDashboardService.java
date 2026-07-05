package com.example.gymmembership.capstone.dashboard;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class CapstoneDashboardService {

    private final CapstoneDashboardRepository dashboardRepository;

    public CapstoneDashboardService(CapstoneDashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    @Transactional(readOnly = true)
    public ManagementDashboardDto getDashboard() {
        LocalDate today = LocalDate.now();
        var zone = ZoneId.systemDefault();
        var startOfMonth = today.withDayOfMonth(1).atStartOfDay(zone).toInstant();
        var startOfNextMonth = today.plusMonths(1).withDayOfMonth(1).atStartOfDay(zone).toInstant();

        return new ManagementDashboardDto(
                dashboardRepository.countActiveMembers(),
                dashboardRepository.findExpiringMemberships(today, today.plusDays(30), PageRequest.of(0, 10)),
                dashboardRepository.totalRevenue(startOfMonth, startOfNextMonth),
                dashboardRepository.rankPlans(PageRequest.of(0, 5))
        );
    }
}
