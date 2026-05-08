package com.example.hrm.dto;

import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.domain.EmploymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmployeeDtos {
    private EmployeeDtos() {
    }

    public record EmployeeRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotBlank(message = "First name is required") String firstName,
        @NotBlank(message = "Last name is required") String lastName,
        @NotBlank(message = "Work email is required") @Email(message = "Work email must be valid") String workEmail,
        @Email(message = "Personal email must be valid") String personalEmail,
        String phone,
        String address,
        LocalDate birthDate,
        String nationality,
        @NotNull(message = "Start date is required") LocalDate startDate,
        LocalDate endDate,
        Long departmentId,
        Long teamId,
        Long managerId,
        @NotBlank(message = "Job title is required") String jobTitle,
        @NotNull(message = "Employment type is required") EmploymentType employmentType,
        @NotNull(message = "Weekly working hours are required") @DecimalMin(value = "1.0", message = "Weekly working hours must be positive") BigDecimal weeklyWorkingHours,
        String officeLocation,
        @NotNull(message = "Status is required") EmployeeStatus status
    ) {
    }

    public record EmployeeResponse(
        Long id,
        String employeeId,
        String firstName,
        String lastName,
        String fullName,
        String workEmail,
        String personalEmail,
        String phone,
        String address,
        LocalDate birthDate,
        String nationality,
        LocalDate startDate,
        LocalDate endDate,
        Long departmentId,
        String departmentName,
        Long teamId,
        String teamName,
        Long managerId,
        String managerName,
        String jobTitle,
        EmploymentType employmentType,
        BigDecimal weeklyWorkingHours,
        String officeLocation,
        EmployeeStatus status,
        boolean missingProfileData
    ) {
    }

    public record EmployeeOption(
        Long id,
        String employeeId,
        String fullName,
        String jobTitle
    ) {
    }
}
