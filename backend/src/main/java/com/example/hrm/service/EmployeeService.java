package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Department;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.domain.Role;
import com.example.hrm.domain.Team;
import com.example.hrm.dto.EmployeeDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.mapper.EmployeeMapper;
import com.example.hrm.repository.DepartmentRepository;
import com.example.hrm.repository.EmployeeRepository;
import com.example.hrm.repository.TeamRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final TeamRepository teamRepository;
    private final EmployeeMapper employeeMapper;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           TeamRepository teamRepository,
                           EmployeeMapper employeeMapper,
                           CurrentUserService currentUserService,
                           AuditService auditService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.teamRepository = teamRepository;
        this.employeeMapper = employeeMapper;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<EmployeeDtos.EmployeeResponse> search(String query, Long departmentId, EmployeeStatus status) {
        AppUser user = currentUserService.currentUser();
        String normalized = query == null || query.isBlank() ? null : "%" + query.toLowerCase() + "%";
        List<Employee> employees = employeeRepository.search(normalized, departmentId, status);
        return employees.stream()
            .filter(employee -> canView(user, employee))
            .map(employeeMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeDtos.EmployeeResponse get(Long id) {
        Employee employee = findEmployee(id);
        assertCanView(currentUserService.currentUser(), employee);
        return employeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDtos.EmployeeOption> options() {
        return employeeRepository.search(null, null, EmployeeStatus.ACTIVE).stream()
            .filter(employee -> canView(currentUserService.currentUser(), employee))
            .map(employeeMapper::toOption)
            .toList();
    }

    @Transactional
    public EmployeeDtos.EmployeeResponse create(EmployeeDtos.EmployeeRequest request) {
        validateDates(request.startDate(), request.endDate());
        if (employeeRepository.existsByEmployeeId(request.employeeId())) {
            throw new BusinessRuleException("Employee ID already exists");
        }
        if (employeeRepository.existsByWorkEmailIgnoreCase(request.workEmail())) {
            throw new BusinessRuleException("Work email already exists");
        }

        Employee employee = new Employee();
        applyRequest(request, employee);
        Employee saved = employeeRepository.save(employee);
        auditService.record("CREATE", "Employee", saved.getId(), "Created employee " + saved.getFullName());
        return employeeMapper.toResponse(saved);
    }

    @Transactional
    public EmployeeDtos.EmployeeResponse update(Long id, EmployeeDtos.EmployeeRequest request) {
        validateDates(request.startDate(), request.endDate());
        Employee employee = findEmployee(id);
        if (employeeRepository.existsByEmployeeIdAndIdNot(request.employeeId(), id)) {
            throw new BusinessRuleException("Employee ID already exists");
        }
        if (employeeRepository.existsByWorkEmailIgnoreCaseAndIdNot(request.workEmail(), id)) {
            throw new BusinessRuleException("Work email already exists");
        }
        applyRequest(request, employee);
        auditService.record("UPDATE", "Employee", employee.getId(), "Updated employee " + employee.getFullName());
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public EmployeeDtos.EmployeeResponse deactivate(Long id) {
        Employee employee = findEmployee(id);
        employee.setStatus(EmployeeStatus.INACTIVE);
        if (employee.getEndDate() == null) {
            employee.setEndDate(LocalDate.now());
        }
        auditService.record("DEACTIVATE", "Employee", employee.getId(), "Deactivated employee " + employee.getFullName());
        return employeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    public boolean canView(AppUser user, Employee employee) {
        if (currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            return true;
        }
        if (user.getEmployee() != null && user.getEmployee().getId().equals(employee.getId())) {
            return true;
        }
        return currentUserService.hasAnyRole(user, Role.MANAGER)
            && employee.getManager() != null
            && user.getEmployee() != null
            && employee.getManager().getId().equals(user.getEmployee().getId());
    }

    public void assertCanView(AppUser user, Employee employee) {
        if (!canView(user, employee)) {
            throw new AccessDeniedException("Employee is outside your scope");
        }
    }

    private void applyRequest(EmployeeDtos.EmployeeRequest request, Employee employee) {
        Department department = request.departmentId() == null ? null : departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Team team = request.teamId() == null ? null : teamRepository.findById(request.teamId())
            .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        Employee manager = request.managerId() == null ? null : findEmployee(request.managerId());
        if (manager != null && employee.getId() != null && manager.getId().equals(employee.getId())) {
            throw new BusinessRuleException("An employee cannot be their own manager");
        }
        if (team != null && department != null && team.getDepartment() != null && !team.getDepartment().getId().equals(department.getId())) {
            throw new BusinessRuleException("Selected team does not belong to selected department");
        }
        employeeMapper.apply(request, employee, department, team, manager);
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate != null && startDate != null && endDate.isBefore(startDate)) {
            throw new BusinessRuleException("End date cannot be before start date");
        }
    }
}
