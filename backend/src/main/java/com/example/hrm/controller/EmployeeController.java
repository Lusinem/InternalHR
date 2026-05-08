package com.example.hrm.controller;

import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.dto.EmployeeDtos;
import com.example.hrm.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<EmployeeDtos.EmployeeResponse> search(@RequestParam(required = false) String query,
                                                      @RequestParam(required = false) Long departmentId,
                                                      @RequestParam(required = false) EmployeeStatus status) {
        return employeeService.search(query, departmentId, status);
    }

    @GetMapping("/options")
    public List<EmployeeDtos.EmployeeOption> options() {
        return employeeService.options();
    }

    @GetMapping("/{id}")
    public EmployeeDtos.EmployeeResponse get(@PathVariable Long id) {
        return employeeService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public EmployeeDtos.EmployeeResponse create(@Valid @RequestBody EmployeeDtos.EmployeeRequest request) {
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public EmployeeDtos.EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeDtos.EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public EmployeeDtos.EmployeeResponse deactivate(@PathVariable Long id) {
        return employeeService.deactivate(id);
    }
}
