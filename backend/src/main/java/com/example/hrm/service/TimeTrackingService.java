package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Role;
import com.example.hrm.domain.TimeEntry;
import com.example.hrm.dto.TimeEntryDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.mapper.TimeEntryMapper;
import com.example.hrm.repository.TimeEntryRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class TimeTrackingService {
    private final TimeEntryRepository timeEntryRepository;
    private final EmployeeService employeeService;
    private final CurrentUserService currentUserService;
    private final TimeEntryMapper timeEntryMapper;
    private final AuditService auditService;

    public TimeTrackingService(TimeEntryRepository timeEntryRepository,
                               EmployeeService employeeService,
                               CurrentUserService currentUserService,
                               TimeEntryMapper timeEntryMapper,
                               AuditService auditService) {
        this.timeEntryRepository = timeEntryRepository;
        this.employeeService = employeeService;
        this.currentUserService = currentUserService;
        this.timeEntryMapper = timeEntryMapper;
        this.auditService = auditService;
    }

    @Transactional
    public TimeEntryDtos.TimeEntryResponse upsert(TimeEntryDtos.TimeEntryRequest request) {
        validateTime(request);
        AppUser user = currentUserService.currentUser();
        Employee employee = resolveEditableEmployee(request.employeeId(), user);

        TimeEntry entry = timeEntryRepository.findByEmployeeIdAndEntryDate(employee.getId(), request.entryDate())
            .orElseGet(() -> new TimeEntry(employee, request.entryDate(), request.startTime(), request.endTime(), request.breakMinutes(), request.note()));
        entry.setEntryDate(request.entryDate());
        entry.setStartTime(request.startTime());
        entry.setEndTime(request.endTime());
        entry.setBreakMinutes(request.breakMinutes());
        entry.setNote(request.note());
        TimeEntry saved = timeEntryRepository.save(entry);
        auditService.record("UPDATE", "TimeEntry", saved.getId(), "Saved time entry for " + employee.getFullName() + " on " + saved.getEntryDate());
        return timeEntryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TimeEntryDtos.MonthlyTimeOverview monthly(Long employeeId, int year, int month) {
        AppUser user = currentUserService.currentUser();
        Employee employee = employeeId == null ? currentUserService.currentEmployee() : employeeService.findEmployee(employeeId);
        employeeService.assertCanView(user, employee);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();
        List<TimeEntry> entries = timeEntryRepository.findMonthlyForEmployee(employee.getId(), from, to);
        BigDecimal totalWorked = entries.stream()
            .map(timeEntryMapper::workedHours)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expected = expectedMonthHours(employee, yearMonth);
        return new TimeEntryDtos.MonthlyTimeOverview(
            employee.getId(),
            employee.getFullName(),
            year,
            month,
            totalWorked,
            expected,
            totalWorked.subtract(expected),
            entries.stream().map(timeEntryMapper::toResponse).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<TimeEntryDtos.TimeEntryResponse> teamEntries(int year, int month) {
        AppUser user = currentUserService.currentUser();
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();
        if (currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            return timeEntryRepository.findMonthlyAll(from, to).stream().map(timeEntryMapper::toResponse).toList();
        }
        if (currentUserService.hasAnyRole(user, Role.MANAGER) && user.getEmployee() != null) {
            return timeEntryRepository.findMonthlyForManagerTeam(user.getEmployee().getId(), from, to).stream()
                .map(timeEntryMapper::toResponse)
                .toList();
        }
        throw new AccessDeniedException("Team time entries are outside your scope");
    }

    private Employee resolveEditableEmployee(Long employeeId, AppUser user) {
        if (employeeId == null) {
            return currentUserService.currentEmployee();
        }
        Employee employee = employeeService.findEmployee(employeeId);
        boolean own = user.getEmployee() != null && user.getEmployee().getId().equals(employeeId);
        if (!own && !currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            throw new AccessDeniedException("You can only edit your own time entries");
        }
        return employee;
    }

    private BigDecimal expectedMonthHours(Employee employee, YearMonth yearMonth) {
        long weekdays = 0;
        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            DayOfWeek dayOfWeek = yearMonth.atDay(day).getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                weekdays++;
            }
        }
        BigDecimal daily = employee.getWeeklyWorkingHours().divide(BigDecimal.valueOf(5), 2, RoundingMode.HALF_UP);
        return daily.multiply(BigDecimal.valueOf(weekdays));
    }

    private void validateTime(TimeEntryDtos.TimeEntryRequest request) {
        if (request.endTime() == null || request.startTime() == null || request.entryDate() == null) {
            throw new BusinessRuleException("Entry date, start time and end time are required");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessRuleException("End time must be after start time");
        }
        long minutes = Duration.between(request.startTime(), request.endTime()).toMinutes();
        if (request.breakMinutes() != null && request.breakMinutes() >= minutes) {
            throw new BusinessRuleException("Break duration must be shorter than the worked time");
        }
    }
}
