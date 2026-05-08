package com.example.hrm.mapper;

import com.example.hrm.domain.Department;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Team;
import com.example.hrm.dto.EmployeeDtos;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {
    public EmployeeDtos.EmployeeResponse toResponse(Employee employee) {
        return new EmployeeDtos.EmployeeResponse(
            employee.getId(),
            employee.getEmployeeId(),
            employee.getFirstName(),
            employee.getLastName(),
            employee.getFullName(),
            employee.getWorkEmail(),
            employee.getPersonalEmail(),
            employee.getPhone(),
            employee.getAddress(),
            employee.getBirthDate(),
            employee.getNationality(),
            employee.getStartDate(),
            employee.getEndDate(),
            employee.getDepartment() == null ? null : employee.getDepartment().getId(),
            employee.getDepartment() == null ? null : employee.getDepartment().getName(),
            employee.getTeam() == null ? null : employee.getTeam().getId(),
            employee.getTeam() == null ? null : employee.getTeam().getName(),
            employee.getManager() == null ? null : employee.getManager().getId(),
            employee.getManager() == null ? null : employee.getManager().getFullName(),
            employee.getJobTitle(),
            employee.getEmploymentType(),
            employee.getWeeklyWorkingHours(),
            employee.getOfficeLocation(),
            employee.getStatus(),
            hasMissingProfileData(employee)
        );
    }

    public EmployeeDtos.EmployeeOption toOption(Employee employee) {
        return new EmployeeDtos.EmployeeOption(
            employee.getId(),
            employee.getEmployeeId(),
            employee.getFullName(),
            employee.getJobTitle()
        );
    }

    public void apply(EmployeeDtos.EmployeeRequest request, Employee employee, Department department, Team team, Employee manager) {
        employee.setEmployeeId(request.employeeId());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setWorkEmail(request.workEmail());
        employee.setPersonalEmail(request.personalEmail());
        employee.setPhone(request.phone());
        employee.setAddress(request.address());
        employee.setBirthDate(request.birthDate());
        employee.setNationality(request.nationality());
        employee.setStartDate(request.startDate());
        employee.setEndDate(request.endDate());
        employee.setDepartment(department);
        employee.setTeam(team);
        employee.setManager(manager);
        employee.setJobTitle(request.jobTitle());
        employee.setEmploymentType(request.employmentType());
        employee.setWeeklyWorkingHours(request.weeklyWorkingHours());
        employee.setOfficeLocation(request.officeLocation());
        employee.setStatus(request.status());
    }

    private boolean hasMissingProfileData(Employee employee) {
        return employee.getPersonalEmail() == null
            || employee.getPhone() == null
            || employee.getAddress() == null
            || employee.getBirthDate() == null
            || employee.getNationality() == null;
    }
}
