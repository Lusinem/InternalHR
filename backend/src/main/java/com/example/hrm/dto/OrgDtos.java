package com.example.hrm.dto;

import java.util.List;

public final class OrgDtos {
    private OrgDtos() {
    }

    public record DepartmentResponse(
        Long id,
        String name,
        String description
    ) {
    }

    public record TeamResponse(
        Long id,
        String name,
        String description,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName,
        int memberCount
    ) {
    }

    public record TeamOverviewResponse(
        TeamResponse team,
        List<EmployeeDtos.EmployeeOption> members
    ) {
    }
}
