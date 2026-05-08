package com.example.hrm.dto;

import java.time.Instant;

public final class NotificationDtos {
    private NotificationDtos() {
    }

    public record NotificationResponse(
        Long id,
        String title,
        String message,
        String link,
        boolean read,
        Instant createdAt
    ) {
    }
}
