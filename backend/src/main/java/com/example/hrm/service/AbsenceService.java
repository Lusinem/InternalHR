package com.example.hrm.service;

import com.example.hrm.domain.Absence;
import com.example.hrm.domain.AbsenceStatus;
import com.example.hrm.domain.AbsenceType;
import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.Role;
import com.example.hrm.dto.AbsenceDtos;
import com.example.hrm.exception.BusinessRuleException;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.mapper.AbsenceMapper;
import com.example.hrm.repository.AbsenceRepository;
import com.example.hrm.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

@Service
public class AbsenceService {
    private static final int ANNUAL_VACATION_ALLOWANCE = 30;
    private static final Set<AbsenceStatus> BLOCKING_STATUSES = Set.of(AbsenceStatus.REQUESTED, AbsenceStatus.APPROVED);

    private final AbsenceRepository absenceRepository;
    private final AppUserRepository appUserRepository;
    private final EmployeeService employeeService;
    private final CurrentUserService currentUserService;
    private final AbsenceMapper absenceMapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public AbsenceService(AbsenceRepository absenceRepository,
                          AppUserRepository appUserRepository,
                          EmployeeService employeeService,
                          CurrentUserService currentUserService,
                          AbsenceMapper absenceMapper,
                          AuditService auditService,
                          NotificationService notificationService) {
        this.absenceRepository = absenceRepository;
        this.appUserRepository = appUserRepository;
        this.employeeService = employeeService;
        this.currentUserService = currentUserService;
        this.absenceMapper = absenceMapper;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<AbsenceDtos.AbsenceResponse> search(Long employeeId, AbsenceStatus status, LocalDate from, LocalDate to) {
        validateRangeIfPresent(from, to);
        AppUser user = currentUserService.currentUser();
        List<Absence> absences;
        if (currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            absences = absenceRepository.search(employeeId, status, from, to);
        } else if (currentUserService.hasAnyRole(user, Role.MANAGER) && user.getEmployee() != null) {
            absences = absenceRepository.findForManagerTeam(user.getEmployee().getId(), from, to).stream()
                .filter(absence -> status == null || absence.getStatus() == status)
                .filter(absence -> employeeId == null || absence.getEmployee().getId().equals(employeeId))
                .toList();
        } else {
            Long currentEmployeeId = currentUserService.currentEmployee().getId();
            absences = absenceRepository.search(currentEmployeeId, status, from, to);
        }
        return absences.stream().map(absenceMapper::toResponse).toList();
    }

    @Transactional
    public AbsenceDtos.AbsenceResponse request(AbsenceDtos.AbsenceCreateRequest request) {
        validateRange(request.startDate(), request.endDate());
        AppUser user = currentUserService.currentUser();
        Employee target = resolveWritableEmployee(request.employeeId(), user);

        if (absenceRepository.existsOverlapping(target.getId(), BLOCKING_STATUSES, request.startDate(), request.endDate())) {
            throw new BusinessRuleException("An overlapping absence request already exists for this employee");
        }

        Absence absence = absenceRepository.save(new Absence(target, request.type(), request.startDate(), request.endDate(), request.reason()));
        auditService.record("CREATE", "Absence", absence.getId(), "Requested " + request.type() + " for " + target.getFullName());

        if (target.getManager() != null) {
            appUserRepository.findByEmployeeId(target.getManager().getId())
                .ifPresent(managerUser -> notificationService.create(
                    managerUser,
                    "Absence approval pending",
                    target.getFullName() + " requested " + request.type(),
                    "/absences"
                ));
        }
        return absenceMapper.toResponse(absence);
    }

    @Transactional
    public AbsenceDtos.AbsenceResponse approve(Long id, AbsenceDtos.AbsenceDecisionRequest request) {
        Absence absence = findAbsence(id);
        assertCanReview(absence);
        transition(absence, AbsenceStatus.APPROVED, request.comment());
        auditService.record("APPROVE", "Absence", absence.getId(), "Approved absence for " + absence.getEmployee().getFullName());
        notifyRequester(absence, "Absence approved", "Your absence request was approved");
        return absenceMapper.toResponse(absence);
    }

    @Transactional
    public AbsenceDtos.AbsenceResponse reject(Long id, AbsenceDtos.AbsenceDecisionRequest request) {
        Absence absence = findAbsence(id);
        assertCanReview(absence);
        transition(absence, AbsenceStatus.REJECTED, request.comment());
        auditService.record("REJECT", "Absence", absence.getId(), "Rejected absence for " + absence.getEmployee().getFullName());
        notifyRequester(absence, "Absence rejected", "Your absence request was rejected");
        return absenceMapper.toResponse(absence);
    }

    @Transactional
    public AbsenceDtos.AbsenceResponse cancel(Long id) {
        Absence absence = findAbsence(id);
        AppUser user = currentUserService.currentUser();
        boolean ownsRequest = user.getEmployee() != null && user.getEmployee().getId().equals(absence.getEmployee().getId());
        if (!ownsRequest && !currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            throw new AccessDeniedException("Only the requester or HR can cancel this absence");
        }
        if (absence.getStatus() == AbsenceStatus.REJECTED || absence.getStatus() == AbsenceStatus.CANCELLED) {
            throw new BusinessRuleException("Only requested or approved absences can be cancelled");
        }
        absence.setStatus(AbsenceStatus.CANCELLED);
        absence.setReviewer(user);
        absence.setDecidedAt(Instant.now());
        auditService.record("CANCEL", "Absence", absence.getId(), "Cancelled absence for " + absence.getEmployee().getFullName());
        return absenceMapper.toResponse(absence);
    }

    @Transactional(readOnly = true)
    public AbsenceDtos.AbsenceBalanceResponse balance(Long employeeId) {
        AppUser user = currentUserService.currentUser();
        Employee employee = employeeId == null ? currentUserService.currentEmployee() : employeeService.findEmployee(employeeId);
        employeeService.assertCanView(user, employee);
        LocalDate yearStart = LocalDate.now().withDayOfYear(1);
        LocalDate yearEnd = yearStart.plusYears(1).minusDays(1);
        List<Absence> absences = absenceRepository.search(employee.getId(), null, yearStart, yearEnd);
        long approvedVacationDays = daysFor(absences, AbsenceStatus.APPROVED, yearStart, yearEnd);
        long pendingVacationDays = daysFor(absences, AbsenceStatus.REQUESTED, yearStart, yearEnd);
        return new AbsenceDtos.AbsenceBalanceResponse(
            employee.getId(),
            employee.getFullName(),
            ANNUAL_VACATION_ALLOWANCE,
            approvedVacationDays,
            pendingVacationDays,
            ANNUAL_VACATION_ALLOWANCE - approvedVacationDays - pendingVacationDays
        );
    }

    @Transactional(readOnly = true)
    public Absence findAbsence(Long id) {
        return absenceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Absence request not found"));
    }

    private Employee resolveWritableEmployee(Long employeeId, AppUser user) {
        if (employeeId == null) {
            return currentUserService.currentEmployee();
        }
        Employee employee = employeeService.findEmployee(employeeId);
        boolean own = user.getEmployee() != null && user.getEmployee().getId().equals(employeeId);
        if (!own && !currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            throw new AccessDeniedException("You can only request absence for yourself");
        }
        return employee;
    }

    private void assertCanReview(Absence absence) {
        AppUser user = currentUserService.currentUser();
        if (absence.getStatus() != AbsenceStatus.REQUESTED) {
            throw new BusinessRuleException("Only requested absences can be approved or rejected");
        }
        if (currentUserService.hasAnyRole(user, Role.HR_ADMIN, Role.SYSTEM_ADMIN)) {
            return;
        }
        boolean directReport = currentUserService.hasAnyRole(user, Role.MANAGER)
            && user.getEmployee() != null
            && absence.getEmployee().getManager() != null
            && absence.getEmployee().getManager().getId().equals(user.getEmployee().getId());
        if (!directReport) {
            throw new AccessDeniedException("Absence is outside your approval scope");
        }
    }

    private void transition(Absence absence, AbsenceStatus status, String comment) {
        AppUser reviewer = currentUserService.currentUser();
        absence.setStatus(status);
        absence.setReviewer(reviewer);
        absence.setDecisionComment(comment);
        absence.setDecidedAt(Instant.now());
    }

    private void notifyRequester(Absence absence, String title, String message) {
        appUserRepository.findByEmployeeId(absence.getEmployee().getId())
            .ifPresent(user -> notificationService.create(user, title, message, "/absences"));
    }

    private long daysFor(List<Absence> absences, AbsenceStatus status, LocalDate yearStart, LocalDate yearEnd) {
        return absences.stream()
            .filter(absence -> absence.getType() == AbsenceType.VACATION)
            .filter(absence -> absence.getStatus() == status)
            .mapToLong(absence -> clippedDays(absence, yearStart, yearEnd))
            .sum();
    }

    private long clippedDays(Absence absence, LocalDate from, LocalDate to) {
        LocalDate start = absence.getStartDate().isBefore(from) ? from : absence.getStartDate();
        LocalDate end = absence.getEndDate().isAfter(to) ? to : absence.getEndDate();
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    private void validateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessRuleException("Start date and end date are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException("End date cannot be before start date");
        }
    }

    private void validateRangeIfPresent(LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new BusinessRuleException("End date cannot be before start date");
        }
    }
}
