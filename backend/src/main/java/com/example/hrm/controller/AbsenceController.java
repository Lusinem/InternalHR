package com.example.hrm.controller;

import com.example.hrm.domain.AbsenceStatus;
import com.example.hrm.dto.AbsenceDtos;
import com.example.hrm.service.AbsenceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/absences")
public class AbsenceController {
    private final AbsenceService absenceService;

    public AbsenceController(AbsenceService absenceService) {
        this.absenceService = absenceService;
    }

    @GetMapping
    public List<AbsenceDtos.AbsenceResponse> search(@RequestParam(required = false) Long employeeId,
                                                    @RequestParam(required = false) AbsenceStatus status,
                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return absenceService.search(employeeId, status, from, to);
    }

    @PostMapping
    public AbsenceDtos.AbsenceResponse request(@Valid @RequestBody AbsenceDtos.AbsenceCreateRequest request) {
        return absenceService.request(request);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER','HR_ADMIN','SYSTEM_ADMIN')")
    public AbsenceDtos.AbsenceResponse approve(@PathVariable Long id, @RequestBody AbsenceDtos.AbsenceDecisionRequest request) {
        return absenceService.approve(id, request);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER','HR_ADMIN','SYSTEM_ADMIN')")
    public AbsenceDtos.AbsenceResponse reject(@PathVariable Long id, @RequestBody AbsenceDtos.AbsenceDecisionRequest request) {
        return absenceService.reject(id, request);
    }

    @PostMapping("/{id}/cancel")
    public AbsenceDtos.AbsenceResponse cancel(@PathVariable Long id) {
        return absenceService.cancel(id);
    }

    @GetMapping("/balance")
    public AbsenceDtos.AbsenceBalanceResponse balance(@RequestParam(required = false) Long employeeId) {
        return absenceService.balance(employeeId);
    }
}
