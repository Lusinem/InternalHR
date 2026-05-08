package com.example.hrm.service;

import com.example.hrm.domain.AuditLog;
import com.example.hrm.domain.AppUser;
import com.example.hrm.mapper.AuditLogMapper;
import com.example.hrm.repository.AuditLogRepository;
import com.example.hrm.dto.AuditLogDtos;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;
    private final CurrentUserService currentUserService;

    public AuditService(AuditLogRepository auditLogRepository, AuditLogMapper auditLogMapper, CurrentUserService currentUserService) {
        this.auditLogRepository = auditLogRepository;
        this.auditLogMapper = auditLogMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void record(String action, String entityType, Object entityId, String summary) {
        auditLogRepository.save(new AuditLog(resolveActor(), action, entityType, String.valueOf(entityId), summary));
    }

    @Transactional
    public void recordAs(String actor, String action, String entityType, Object entityId, String summary) {
        auditLogRepository.save(new AuditLog(actor, action, entityType, String.valueOf(entityId), summary));
    }

    @Transactional(readOnly = true)
    public List<AuditLogDtos.AuditLogResponse> latest() {
        return auditLogRepository.findTop100ByOrderByTimestampDesc().stream()
            .map(auditLogMapper::toResponse)
            .toList();
    }

    private String resolveActor() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return "system";
        }
        try {
            AppUser user = currentUserService.currentUser();
            return user.getDisplayName();
        } catch (RuntimeException ex) {
            return "system";
        }
    }
}
