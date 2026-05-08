package com.example.hrm.mapper;

import com.example.hrm.domain.Absence;
import com.example.hrm.dto.AbsenceDtos;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

@Component
public class AbsenceMapper {
    public AbsenceDtos.AbsenceResponse toResponse(Absence absence) {
        return new AbsenceDtos.AbsenceResponse(
            absence.getId(),
            absence.getEmployee().getId(),
            absence.getEmployee().getFullName(),
            absence.getEmployee().getTeam() == null ? null : absence.getEmployee().getTeam().getName(),
            absence.getType(),
            absence.getStartDate(),
            absence.getEndDate(),
            ChronoUnit.DAYS.between(absence.getStartDate(), absence.getEndDate()) + 1,
            absence.getStatus(),
            absence.getReason(),
            absence.getReviewer() == null ? null : absence.getReviewer().getDisplayName(),
            absence.getDecisionComment(),
            absence.getRequestedAt(),
            absence.getDecidedAt()
        );
    }
}
