package com.example.hrm.mapper;

import com.example.hrm.domain.DocumentRecord;
import com.example.hrm.dto.DocumentDtos;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DocumentMapper {
    public DocumentDtos.DocumentResponse toResponse(DocumentRecord document) {
        LocalDate today = LocalDate.now();
        boolean expired = document.getExpiryDate() != null && document.getExpiryDate().isBefore(today);
        boolean expiringSoon = document.getExpiryDate() != null
            && !expired
            && !document.getExpiryDate().isAfter(today.plusDays(30));
        return new DocumentDtos.DocumentResponse(
            document.getId(),
            document.getEmployee().getId(),
            document.getEmployee().getFullName(),
            document.getCategory(),
            document.getTitle(),
            document.getReference(),
            document.getIssueDate(),
            document.getExpiryDate(),
            expired,
            expiringSoon,
            document.getNotes(),
            document.getCreatedBy() == null ? null : document.getCreatedBy().getDisplayName(),
            document.getCreatedAt()
        );
    }
}
