package com.example.hrm.dto;

import java.time.Instant;

public final class AuditLogDtos {
    private AuditLogDtos() {
    }

    public record AuditLogResponse(
        Long id,
        String actor,
        String action,
        String entityType,
        String entityId,
        Instant timestamp,
        String summary
    ) {
    }
}
