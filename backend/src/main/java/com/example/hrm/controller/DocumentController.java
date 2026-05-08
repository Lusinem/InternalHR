package com.example.hrm.controller;

import com.example.hrm.domain.DocumentCategory;
import com.example.hrm.dto.DocumentDtos;
import com.example.hrm.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public List<DocumentDtos.DocumentResponse> search(@RequestParam(required = false) Long employeeId,
                                                      @RequestParam(required = false) DocumentCategory category) {
        return documentService.search(employeeId, category);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public DocumentDtos.DocumentResponse create(@Valid @RequestBody DocumentDtos.DocumentRequest request) {
        return documentService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public DocumentDtos.DocumentResponse update(@PathVariable Long id, @Valid @RequestBody DocumentDtos.DocumentRequest request) {
        return documentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN','SYSTEM_ADMIN')")
    public void delete(@PathVariable Long id) {
        documentService.delete(id);
    }

    @GetMapping("/expiring")
    public List<DocumentDtos.DocumentResponse> expiring(@RequestParam(defaultValue = "30") int days) {
        return documentService.expiringOrExpired(days);
    }

    @GetMapping("/missing")
    public List<DocumentDtos.MissingDocumentResponse> missing() {
        return documentService.missingRequiredDocuments();
    }
}
