package com.example.hrm.mapper;

import com.example.hrm.domain.AuditLog;
import com.example.hrm.dto.AuditLogDtos;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {
    public AuditLogDtos.AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogDtos.AuditLogResponse(
            log.getId(),
            log.getActor(),
            log.getAction(),
            log.getEntityType(),
            log.getEntityId(),
            log.getTimestamp(),
            log.getSummary()
        );
    }
}
