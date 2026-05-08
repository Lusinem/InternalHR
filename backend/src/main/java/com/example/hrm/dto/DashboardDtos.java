package com.example.hrm.dto;

import java.time.LocalDate;
import java.util.List;

public final class DashboardDtos {
    private DashboardDtos() {
    }

    public record DashboardSummary(
        long headcount,
        long activeEmployees,
        long absencesThisMonth,
        long pendingApprovals,
        long expiringDocuments,
        long missingEmployeeData,
        List<DepartmentHeadcount> employeesByDepartment,
        List<ContractEnding> upcomingContractEndings,
        List<DocumentDtos.DocumentResponse> expiringDocumentItems,
        List<EmployeeDtos.EmployeeResponse> missingEmployeeDataItems
    ) {
    }

    public record DepartmentHeadcount(
        String department,
        long count
    ) {
    }

    public record ContractEnding(
        Long employeeId,
        String employeeName,
        String employeeNumber,
        LocalDate endDate,
        String departmentName
    ) {
    }
}
