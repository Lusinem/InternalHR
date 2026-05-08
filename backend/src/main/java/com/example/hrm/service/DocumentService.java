package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.DocumentCategory;
import com.example.hrm.domain.DocumentRecord;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Role;
import com.example.hrm.dto.DocumentDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.mapper.DocumentMapper;
import com.example.hrm.repository.DocumentRecordRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DocumentService {
    private final DocumentRecordRepository documentRepository;
    private final EmployeeService employeeService;
    private final CurrentUserService currentUserService;
    private final DocumentMapper documentMapper;
    private final AuditService auditService;

    public DocumentService(DocumentRecordRepository documentRepository,
                           EmployeeService employeeService,
                           CurrentUserService currentUserService,
                           DocumentMapper documentMapper,
                           AuditService auditService) {
        this.documentRepository = documentRepository;
        this.employeeService = employeeService;
        this.currentUserService = currentUserService;
        this.documentMapper = documentMapper;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> search(Long employeeId, DocumentCategory category) {
        AppUser user = currentUserService.currentUser();
        List<DocumentRecord> documents;
        if (currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            documents = documentRepository.search(employeeId, category);
        } else if (currentUserService.hasAnyRole(user, Role.MANAGER) && user.getEmployee() != null) {
            documents = documentRepository.search(employeeId, category).stream()
                .filter(document -> employeeService.canView(user, document.getEmployee()))
                .toList();
        } else {
            documents = documentRepository.search(currentUserService.currentEmployee().getId(), category);
        }
        return documents.stream().map(documentMapper::toResponse).toList();
    }

    @Transactional
    public DocumentDtos.DocumentResponse create(DocumentDtos.DocumentRequest request) {
        validateDates(request);
        AppUser user = currentUserService.currentUser();
        Employee employee = employeeService.findEmployee(request.employeeId());
        DocumentRecord document = new DocumentRecord(
            employee,
            request.category(),
            request.title(),
            request.reference(),
            request.issueDate(),
            request.expiryDate(),
            request.notes(),
            user
        );
        DocumentRecord saved = documentRepository.save(document);
        auditService.record("CREATE", "Document", saved.getId(), "Assigned " + request.category() + " document to " + employee.getFullName());
        return documentMapper.toResponse(saved);
    }

    @Transactional
    public DocumentDtos.DocumentResponse update(Long id, DocumentDtos.DocumentRequest request) {
        validateDates(request);
        DocumentRecord document = findDocument(id);
        Employee employee = employeeService.findEmployee(request.employeeId());
        document.setEmployee(employee);
        document.setCategory(request.category());
        document.setTitle(request.title());
        document.setReference(request.reference());
        document.setIssueDate(request.issueDate());
        document.setExpiryDate(request.expiryDate());
        document.setNotes(request.notes());
        auditService.record("UPDATE", "Document", document.getId(), "Updated document " + document.getTitle());
        return documentMapper.toResponse(document);
    }

    @Transactional
    public void delete(Long id) {
        DocumentRecord document = findDocument(id);
        documentRepository.delete(document);
        auditService.record("DELETE", "Document", id, "Deleted document " + document.getTitle());
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> expiringOrExpired(int days) {
        LocalDate horizon = LocalDate.now().plusDays(days);
        AppUser user = currentUserService.currentUser();
        return documentRepository.findExpiredOrExpiring(horizon).stream()
            .filter(document -> employeeService.canView(user, document.getEmployee()))
            .map(documentMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.MissingDocumentResponse> missingRequiredDocuments() {
        AppUser user = currentUserService.currentUser();
        return employeeService.search(null, null, null).stream()
            .filter(employee -> employee.status().name().equals("ACTIVE"))
            .filter(employee -> employeeService.canView(user, employeeService.findEmployee(employee.id())))
            .filter(employee -> !documentRepository.existsByEmployeeIdAndCategory(employee.id(), DocumentCategory.CONTRACT))
            .map(employee -> new DocumentDtos.MissingDocumentResponse(employee.id(), employee.fullName(), employee.employeeId(), DocumentCategory.CONTRACT.name()))
            .toList();
    }

    @Transactional(readOnly = true)
    public DocumentRecord findDocument(Long id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    private void validateDates(DocumentDtos.DocumentRequest request) {
        if (request.expiryDate() != null && request.issueDate() != null && request.expiryDate().isBefore(request.issueDate())) {
            throw new BusinessRuleException("Expiry date cannot be before issue date");
        }
    }
}
