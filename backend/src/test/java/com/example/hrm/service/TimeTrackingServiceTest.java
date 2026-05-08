package com.example.hrm.service;

import com.example.hrm.dto.TimeEntryDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.mapper.TimeEntryMapper;
import com.example.hrm.repository.TimeEntryRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class TimeTrackingServiceTest {
    private final TimeTrackingService service = new TimeTrackingService(
        mock(TimeEntryRepository.class),
        mock(EmployeeService.class),
        mock(CurrentUserService.class),
        new TimeEntryMapper(),
        mock(AuditService.class)
    );

    @Test
    void rejectsEntriesWhereEndTimeIsBeforeStartTime() {
        TimeEntryDtos.TimeEntryRequest request = new TimeEntryDtos.TimeEntryRequest(
            null,
            LocalDate.now(),
            LocalTime.of(17, 0),
            LocalTime.of(9, 0),
            30,
            "Invalid"
        );

        assertThatThrownBy(() -> service.upsert(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("End time must be after start time");
    }

    @Test
    void rejectsBreaksLongerThanWorkedTime() {
        TimeEntryDtos.TimeEntryRequest request = new TimeEntryDtos.TimeEntryRequest(
            null,
            LocalDate.now(),
            LocalTime.of(9, 0),
            LocalTime.of(10, 0),
            60,
            "Invalid"
        );

        assertThatThrownBy(() -> service.upsert(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Break duration must be shorter than the worked time");
    }
}
