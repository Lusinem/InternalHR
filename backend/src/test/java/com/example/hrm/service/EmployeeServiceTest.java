package com.example.hrm.service;

import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.domain.EmploymentType;
import com.example.hrm.dto.EmployeeDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.mapper.EmployeeMapper;
import com.example.hrm.repository.DepartmentRepository;
import com.example.hrm.repository.EmployeeRepository;
import com.example.hrm.repository.TeamRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EmployeeServiceTest {
    private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
    private final EmployeeService service = new EmployeeService(
        employeeRepository,
        mock(DepartmentRepository.class),
        mock(TeamRepository.class),
        new EmployeeMapper(),
        mock(CurrentUserService.class),
        mock(AuditService.class)
    );

    @Test
    void rejectsDuplicateEmployeeIds() {
        EmployeeDtos.EmployeeRequest request = validRequest();
        when(employeeRepository.existsByEmployeeId("EMP-9000")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Employee ID already exists");
    }

    @Test
    void rejectsEndDatesBeforeStartDate() {
        EmployeeDtos.EmployeeRequest request = new EmployeeDtos.EmployeeRequest(
            "EMP-9000",
            "Test",
            "User",
            "test.user@example.com",
            null,
            null,
            null,
            null,
            null,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 1),
            null,
            null,
            null,
            "Analyst",
            EmploymentType.FULL_TIME,
            BigDecimal.valueOf(40),
            "Berlin",
            EmployeeStatus.ACTIVE
        );

        assertThatThrownBy(() -> service.create(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("End date cannot be before start date");
    }

    private EmployeeDtos.EmployeeRequest validRequest() {
        return new EmployeeDtos.EmployeeRequest(
            "EMP-9000",
            "Test",
            "User",
            "test.user@example.com",
            null,
            null,
            null,
            null,
            null,
            LocalDate.of(2026, 1, 1),
            null,
            null,
            null,
            null,
            "Analyst",
            EmploymentType.FULL_TIME,
            BigDecimal.valueOf(40),
            "Berlin",
            EmployeeStatus.ACTIVE
        );
    }
}
