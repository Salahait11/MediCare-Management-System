package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.service.DashboardService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/kpis")
    public ApiResponse kpis() {
        return dashboardService.getKpis();
    }

    @GetMapping("/action")
    public ApiResponse actionDashboard() {
        return dashboardService.getActionDashboard();
    }
}
