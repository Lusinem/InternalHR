package com.example.hrm.service;

import com.example.hrm.domain.Absence;
import com.example.hrm.domain.AbsenceStatus;
import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.DocumentRecord;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.dto.DashboardDtos;
import com.example.hrm.mapper.DocumentMapper;
import com.example.hrm.mapper.EmployeeMapper;
import com.example.hrm.repository.AbsenceRepository;
import com.example.hrm.repository.DocumentRecordRepository;
import com.example.hrm.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final EmployeeRepository employeeRepository;
    private final AbsenceRepository absenceRepository;
    private final DocumentRecordRepository documentRepository;
    private final EmployeeMapper employeeMapper;
    private final DocumentMapper documentMapper;
    private final CurrentUserService currentUserService;
    private final EmployeeService employeeService;

    public DashboardService(EmployeeRepository employeeRepository,
                            AbsenceRepository absenceRepository,
                            DocumentRecordRepository documentRepository,
                            EmployeeMapper employeeMapper,
                            DocumentMapper documentMapper,
                            CurrentUserService currentUserService,
                            EmployeeService employeeService) {
        this.employeeRepository = employeeRepository;
        this.absenceRepository = absenceRepository;
        this.documentRepository = documentRepository;
        this.employeeMapper = employeeMapper;
        this.documentMapper = documentMapper;
        this.currentUserService = currentUserService;
        this.employeeService = employeeService;
    }

    @Transactional(readOnly = true)
    public DashboardDtos.DashboardSummary summary() {
        AppUser user = currentUserService.currentUser();
        LocalDate today = LocalDate.now();
        YearMonth month = YearMonth.from(today);
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();
        LocalDate contractHorizon = today.plusDays(90);
        LocalDate documentHorizon = today.plusDays(30);

        List<Employee> visibleEmployees = employeeRepository.search(null, null, null).stream()
            .filter(employee -> employeeService.canView(user, employee))
            .toList();
        List<Absence> visibleMonthAbsences = absenceRepository.search(null, null, monthStart, monthEnd).stream()
            .filter(absence -> employeeService.canView(user, absence.getEmployee()))
            .toList();
        List<DocumentRecord> visibleExpiringDocuments = documentRepository.findExpiredOrExpiring(documentHorizon).stream()
            .filter(document -> employeeService.canView(user, document.getEmployee()))
            .toList();
        List<Employee> missingData = visibleEmployees.stream()
            .filter(employee -> employee.getStatus() == EmployeeStatus.ACTIVE)
            .filter(employee -> employee.getPersonalEmail() == null
                || employee.getPhone() == null
                || employee.getAddress() == null
                || employee.getBirthDate() == null
                || employee.getNationality() == null)
            .toList();

        Map<String, Long> byDepartment = visibleEmployees.stream()
            .filter(employee -> employee.getStatus() == EmployeeStatus.ACTIVE)
            .collect(Collectors.groupingBy(
                employee -> employee.getDepartment() == null ? "Unassigned" : employee.getDepartment().getName(),
                Collectors.counting()
            ));

        List<Employee> contractEndings = employeeRepository.findUpcomingContractEndings(today, contractHorizon).stream()
            .filter(employee -> employeeService.canView(user, employee))
            .toList();

        return new DashboardDtos.DashboardSummary(
            visibleEmployees.size(),
            visibleEmployees.stream().filter(employee -> employee.getStatus() == EmployeeStatus.ACTIVE).count(),
            visibleMonthAbsences.stream().filter(absence -> absence.getStatus() == AbsenceStatus.APPROVED).count(),
            visibleMonthAbsences.stream().filter(absence -> absence.getStatus() == AbsenceStatus.REQUESTED).count(),
            visibleExpiringDocuments.size(),
            missingData.size(),
            byDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new DashboardDtos.DepartmentHeadcount(entry.getKey(), entry.getValue()))
                .toList(),
            contractEndings.stream()
                .map(employee -> new DashboardDtos.ContractEnding(
                    employee.getId(),
                    employee.getFullName(),
                    employee.getEmployeeId(),
                    employee.getEndDate(),
                    employee.getDepartment() == null ? null : employee.getDepartment().getName()
                ))
                .toList(),
            visibleExpiringDocuments.stream()
                .sorted(Comparator.comparing(DocumentRecord::getExpiryDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(8)
                .map(documentMapper::toResponse)
                .toList(),
            missingData.stream()
                .limit(8)
                .map(employeeMapper::toResponse)
                .toList()
        );
    }
}
