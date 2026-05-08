package com.example.hrm.controller;

import com.example.hrm.dto.DashboardDtos;
import com.example.hrm.dto.NotificationDtos;
import com.example.hrm.service.DashboardService;
import com.example.hrm.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    private final NotificationService notificationService;

    public DashboardController(DashboardService dashboardService, NotificationService notificationService) {
        this.dashboardService = dashboardService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public DashboardDtos.DashboardSummary summary() {
        return dashboardService.summary();
    }

    @GetMapping("/notifications")
    public List<NotificationDtos.NotificationResponse> notifications() {
        return notificationService.currentUserNotifications();
    }
}
