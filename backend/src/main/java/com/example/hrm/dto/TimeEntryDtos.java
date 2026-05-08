package com.example.hrm.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class TimeEntryDtos {
    private TimeEntryDtos() {
    }

    public record TimeEntryRequest(
        Long employeeId,
        @NotNull(message = "Entry date is required") LocalDate entryDate,
        @NotNull(message = "Start time is required") LocalTime startTime,
        @NotNull(message = "End time is required") LocalTime endTime,
        @NotNull(message = "Break duration is required") @Min(value = 0, message = "Break duration cannot be negative") Integer breakMinutes,
        String note
    ) {
    }

    public record TimeEntryResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate entryDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer breakMinutes,
        BigDecimal workedHours,
        BigDecimal expectedHours,
        BigDecimal overtimeHours,
        String note
    ) {
    }

    public record MonthlyTimeOverview(
        Long employeeId,
        String employeeName,
        int year,
        int month,
        BigDecimal totalWorkedHours,
        BigDecimal expectedHours,
        BigDecimal overtimeHours,
        List<TimeEntryResponse> entries
    ) {
    }
}
