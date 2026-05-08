package com.example.hrm.dto;

import com.example.hrm.domain.DocumentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

public final class DocumentDtos {
    private DocumentDtos() {
    }

    public record DocumentRequest(
        @NotNull(message = "Employee is required") Long employeeId,
        @NotNull(message = "Category is required") DocumentCategory category,
        @NotBlank(message = "Title is required") String title,
        String reference,
        LocalDate issueDate,
        LocalDate expiryDate,
        String notes
    ) {
    }

    public record DocumentResponse(
        Long id,
        Long employeeId,
        String employeeName,
        DocumentCategory category,
        String title,
        String reference,
        LocalDate issueDate,
        LocalDate expiryDate,
        boolean expired,
        boolean expiringSoon,
        String notes,
        String createdByName,
        Instant createdAt
    ) {
    }

    public record MissingDocumentResponse(
        Long employeeId,
        String employeeName,
        String employeeNumber,
        String missingCategory
    ) {
    }
}
