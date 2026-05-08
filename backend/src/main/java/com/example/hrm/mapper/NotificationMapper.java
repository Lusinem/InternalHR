package com.example.hrm.mapper;

import com.example.hrm.domain.Notification;
import com.example.hrm.dto.NotificationDtos;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationDtos.NotificationResponse toResponse(Notification notification) {
        return new NotificationDtos.NotificationResponse(
            notification.getId(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getLink(),
            notification.isReadFlag(),
            notification.getCreatedAt()
        );
    }
}
