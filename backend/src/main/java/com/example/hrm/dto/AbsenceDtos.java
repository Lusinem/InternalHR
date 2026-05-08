package com.example.hrm.dto;

import com.example.hrm.domain.AbsenceStatus;
import com.example.hrm.domain.AbsenceType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

public final class AbsenceDtos {
    private AbsenceDtos() {
    }

    public record AbsenceCreateRequest(
        Long employeeId,
        @NotNull(message = "Absence type is required") AbsenceType type,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "End date is required") LocalDate endDate,
        String reason
    ) {
    }

    public record AbsenceDecisionRequest(
        String comment
    ) {
    }

    public record AbsenceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String teamName,
        AbsenceType type,
        LocalDate startDate,
        LocalDate endDate,
        long days,
        AbsenceStatus status,
        String reason,
        String reviewerName,
        String decisionComment,
        Instant requestedAt,
        Instant decidedAt
    ) {
    }

    public record AbsenceBalanceResponse(
        Long employeeId,
        String employeeName,
        int annualAllowanceDays,
        long approvedVacationDays,
        long pendingVacationDays,
        long remainingVacationDays
    ) {
    }
}
