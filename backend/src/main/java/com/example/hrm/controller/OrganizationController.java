package com.example.hrm.controller;

import com.example.hrm.dto.EmployeeDtos;
import com.example.hrm.dto.OrgDtos;
import com.example.hrm.service.OrganizationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrganizationController {
    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/api/departments")
    public List<OrgDtos.DepartmentResponse> departments() {
        return organizationService.departments();
    }

    @GetMapping("/api/teams")
    public List<OrgDtos.TeamOverviewResponse> teams() {
        return organizationService.teams();
    }

    @GetMapping("/api/teams/direct-reports")
    public List<EmployeeDtos.EmployeeOption> directReports(@RequestParam(required = false) Long managerId) {
        return organizationService.directReports(managerId);
    }
}
