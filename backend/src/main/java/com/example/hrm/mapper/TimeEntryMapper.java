package com.example.hrm.mapper;

import com.example.hrm.domain.TimeEntry;
import com.example.hrm.dto.TimeEntryDtos;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Component
public class TimeEntryMapper {
    public TimeEntryDtos.TimeEntryResponse toResponse(TimeEntry entry) {
        BigDecimal worked = workedHours(entry);
        BigDecimal expected = expectedDailyHours(entry);
        return new TimeEntryDtos.TimeEntryResponse(
            entry.getId(),
            entry.getEmployee().getId(),
            entry.getEmployee().getFullName(),
            entry.getEntryDate(),
            entry.getStartTime(),
            entry.getEndTime(),
            entry.getBreakMinutes(),
            worked,
            expected,
            worked.subtract(expected),
            entry.getNote()
        );
    }

    public BigDecimal workedHours(TimeEntry entry) {
        long minutes = Duration.between(entry.getStartTime(), entry.getEndTime()).toMinutes() - entry.getBreakMinutes();
        return BigDecimal.valueOf(minutes)
            .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal expectedDailyHours(TimeEntry entry) {
        return entry.getEmployee().getWeeklyWorkingHours()
            .divide(BigDecimal.valueOf(5), 2, RoundingMode.HALF_UP);
    }
}
