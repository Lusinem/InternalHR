package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Role;
import com.example.hrm.domain.Team;
import com.example.hrm.dto.EmployeeDtos;
import com.example.hrm.dto.OrgDtos;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.mapper.EmployeeMapper;
import com.example.hrm.mapper.OrgMapper;
import com.example.hrm.repository.DepartmentRepository;
import com.example.hrm.repository.EmployeeRepository;
import com.example.hrm.repository.TeamRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrganizationService {
    private final DepartmentRepository departmentRepository;
    private final TeamRepository teamRepository;
    private final EmployeeRepository employeeRepository;
    private final OrgMapper orgMapper;
    private final EmployeeMapper employeeMapper;
    private final CurrentUserService currentUserService;

    public OrganizationService(DepartmentRepository departmentRepository,
                               TeamRepository teamRepository,
                               EmployeeRepository employeeRepository,
                               OrgMapper orgMapper,
                               EmployeeMapper employeeMapper,
                               CurrentUserService currentUserService) {
        this.departmentRepository = departmentRepository;
        this.teamRepository = teamRepository;
        this.employeeRepository = employeeRepository;
        this.orgMapper = orgMapper;
        this.employeeMapper = employeeMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.DepartmentResponse> departments() {
        return departmentRepository.findAll().stream()
            .map(orgMapper::toDepartment)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<OrgDtos.TeamOverviewResponse> teams() {
        return teamRepository.findAllForOverview().stream()
            .map(this::toOverview)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeDtos.EmployeeOption> directReports(Long managerId) {
        AppUser user = currentUserService.currentUser();
        Long resolvedManagerId = managerId == null && user.getEmployee() != null ? user.getEmployee().getId() : managerId;
        if (resolvedManagerId == null) {
            throw new ResourceNotFoundException("Manager not found");
        }
        if (!currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)
            && (user.getEmployee() == null || !user.getEmployee().getId().equals(resolvedManagerId))) {
            throw new AccessDeniedException("Direct reports are outside your scope");
        }
        return employeeRepository.findByManagerIdOrderByLastNameAscFirstNameAsc(resolvedManagerId).stream()
            .map(employeeMapper::toOption)
            .toList();
    }

    private OrgDtos.TeamOverviewResponse toOverview(Team team) {
        List<Employee> members = employeeRepository.findByTeamIdOrderByLastNameAscFirstNameAsc(team.getId());
        return new OrgDtos.TeamOverviewResponse(
            orgMapper.toTeam(team, members.size()),
            members.stream().map(employeeMapper::toOption).toList()
        );
    }
}
