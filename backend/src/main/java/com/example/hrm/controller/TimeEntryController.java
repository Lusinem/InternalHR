package com.example.hrm.controller;

import com.example.hrm.dto.TimeEntryDtos;
import com.example.hrm.service.TimeTrackingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/time-entries")
public class TimeEntryController {
    private final TimeTrackingService timeTrackingService;

    public TimeEntryController(TimeTrackingService timeTrackingService) {
        this.timeTrackingService = timeTrackingService;
    }

    @PostMapping
    public TimeEntryDtos.TimeEntryResponse upsert(@Valid @RequestBody TimeEntryDtos.TimeEntryRequest request) {
        return timeTrackingService.upsert(request);
    }

    @GetMapping("/monthly")
    public TimeEntryDtos.MonthlyTimeOverview monthly(@RequestParam(required = false) Long employeeId,
                                                     @RequestParam(required = false) Integer year,
                                                     @RequestParam(required = false) Integer month) {
        LocalDate today = LocalDate.now();
        return timeTrackingService.monthly(
            employeeId,
            year == null ? today.getYear() : year,
            month == null ? today.getMonthValue() : month
        );
    }

    @GetMapping("/team")
    public List<TimeEntryDtos.TimeEntryResponse> team(@RequestParam(required = false) Integer year,
                                                      @RequestParam(required = false) Integer month) {
        LocalDate today = LocalDate.now();
        return timeTrackingService.teamEntries(
            year == null ? today.getYear() : year,
            month == null ? today.getMonthValue() : month
        );
    }
}
