package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Notification;
import com.example.hrm.dto.NotificationDtos;
import com.example.hrm.mapper.NotificationMapper;
import com.example.hrm.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final CurrentUserService currentUserService;

    public NotificationService(NotificationRepository notificationRepository, NotificationMapper notificationMapper, CurrentUserService currentUserService) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void create(AppUser recipient, String title, String message, String link) {
        notificationRepository.save(new Notification(recipient, title, message, link));
    }

    @Transactional(readOnly = true)
    public List<NotificationDtos.NotificationResponse> currentUserNotifications() {
        AppUser user = currentUserService.currentUser();
        return notificationRepository.findTop10ByRecipientUsernameIgnoreCaseOrRecipientIsNullOrderByCreatedAtDesc(user.getUsername()).stream()
            .map(notificationMapper::toResponse)
            .toList();
    }
}
