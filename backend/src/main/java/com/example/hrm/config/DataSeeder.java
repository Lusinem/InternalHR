package com.example.hrm.config;

import com.example.hrm.domain.Absence;
import com.example.hrm.domain.AbsenceStatus;
import com.example.hrm.domain.AbsenceType;
import com.example.hrm.domain.AppUser;
import com.example.hrm.domain.Department;
import com.example.hrm.domain.DocumentCategory;
import com.example.hrm.domain.DocumentRecord;
import com.example.hrm.domain.Employee;
import com.example.hrm.domain.EmployeeStatus;
import com.example.hrm.domain.EmploymentType;
import com.example.hrm.domain.Notification;
import com.example.hrm.domain.Role;
import com.example.hrm.domain.Team;
import com.example.hrm.domain.TimeEntry;
import com.example.hrm.repository.AbsenceRepository;
import com.example.hrm.repository.AppUserRepository;
import com.example.hrm.repository.DepartmentRepository;
import com.example.hrm.repository.DocumentRecordRepository;
import com.example.hrm.repository.EmployeeRepository;
import com.example.hrm.repository.NotificationRepository;
import com.example.hrm.repository.TeamRepository;
import com.example.hrm.repository.TimeEntryRepository;
import com.example.hrm.service.AuditService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedDemoData(SeedRunner runner) {
        return args -> runner.seed();
    }

    @Configuration
    static class SeedRunner {
        private final DepartmentRepository departmentRepository;
        private final TeamRepository teamRepository;
        private final EmployeeRepository employeeRepository;
        private final AppUserRepository userRepository;
        private final AbsenceRepository absenceRepository;
        private final TimeEntryRepository timeEntryRepository;
        private final DocumentRecordRepository documentRepository;
        private final NotificationRepository notificationRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuditService auditService;

        SeedRunner(DepartmentRepository departmentRepository,
                   TeamRepository teamRepository,
                   EmployeeRepository employeeRepository,
                   AppUserRepository userRepository,
                   AbsenceRepository absenceRepository,
                   TimeEntryRepository timeEntryRepository,
                   DocumentRecordRepository documentRepository,
                   NotificationRepository notificationRepository,
                   PasswordEncoder passwordEncoder,
                   AuditService auditService) {
            this.departmentRepository = departmentRepository;
            this.teamRepository = teamRepository;
            this.employeeRepository = employeeRepository;
            this.userRepository = userRepository;
            this.absenceRepository = absenceRepository;
            this.timeEntryRepository = timeEntryRepository;
            this.documentRepository = documentRepository;
            this.notificationRepository = notificationRepository;
            this.passwordEncoder = passwordEncoder;
            this.auditService = auditService;
        }

        @Transactional
        public void seed() {
            if (userRepository.count() > 0) {
                return;
            }

            Department product = departmentRepository.save(new Department("Product", "Product management and design"));
            Department engineering = departmentRepository.save(new Department("Engineering", "Software delivery and platform operations"));
            Department people = departmentRepository.save(new Department("People", "HR operations and employee experience"));
            Department finance = departmentRepository.save(new Department("Finance", "Planning, accounting and payroll coordination"));

            Team platform = teamRepository.save(new Team("Platform", "Core application and infrastructure", engineering));
            Team experience = teamRepository.save(new Team("Employee Experience", "People programs and support", people));
            Team productOps = teamRepository.save(new Team("Product Operations", "Roadmap operations and delivery planning", product));
            Team accounting = teamRepository.save(new Team("Accounting", "Payroll support and finance operations", finance));

            Employee martin = employee("EMP-1001", "Martin", "Weber", "manager@demo.local", "martin.weber@example.com", "Senior Engineering Manager", engineering, platform, null, EmploymentType.FULL_TIME, "Berlin", EmployeeStatus.ACTIVE);
            Employee lena = employee("EMP-1002", "Lena", "Fischer", "employee@demo.local", "lena.fischer@example.com", "Frontend Engineer", engineering, platform, martin, EmploymentType.FULL_TIME, "Berlin", EmployeeStatus.ACTIVE);
            Employee noah = employee("EMP-1003", "Noah", "Schmidt", "noah.schmidt@demo.local", null, "Backend Engineer", engineering, platform, martin, EmploymentType.FULL_TIME, "Remote", EmployeeStatus.ACTIVE);
            Employee ava = employee("EMP-1004", "Ava", "Keller", "hr@demo.local", "ava.keller@example.com", "HR Business Partner", people, experience, null, EmploymentType.FULL_TIME, "Berlin", EmployeeStatus.ACTIVE);
            Employee mia = employee("EMP-1005", "Mia", "Brandt", "mia.brandt@demo.local", "mia.brandt@example.com", "Product Operations Lead", product, productOps, null, EmploymentType.PART_TIME, "Munich", EmployeeStatus.ACTIVE);
            Employee elias = employee("EMP-1006", "Elias", "Hoffmann", "elias.hoffmann@demo.local", "elias.hoffmann@example.com", "Finance Specialist", finance, accounting, mia, EmploymentType.FULL_TIME, "Hamburg", EmployeeStatus.ACTIVE);
            Employee adminEmployee = employee("EMP-1007", "Sam", "Admin", "admin@demo.local", "sam.admin@example.com", "System Administrator", engineering, platform, martin, EmploymentType.FULL_TIME, "Berlin", EmployeeStatus.ACTIVE);
            elias.setEndDate(LocalDate.now().plusDays(50));

            employeeRepository.saveAll(List.of(martin, lena, noah, ava, mia, elias, adminEmployee));
            platform.setManager(martin);
            experience.setManager(ava);
            productOps.setManager(mia);
            accounting.setManager(mia);

            String password = passwordEncoder.encode("password");
            AppUser employeeUser = userRepository.save(new AppUser("employee@demo.local", password, "Lena Fischer", "employee@demo.local", lena, Set.of(Role.EMPLOYEE)));
            AppUser managerUser = userRepository.save(new AppUser("manager@demo.local", password, "Martin Weber", "manager@demo.local", martin, Set.of(Role.EMPLOYEE, Role.MANAGER)));
            AppUser hrUser = userRepository.save(new AppUser("hr@demo.local", password, "Ava Keller", "hr@demo.local", ava, Set.of(Role.EMPLOYEE, Role.HR_ADMIN)));
            AppUser adminUser = userRepository.save(new AppUser("admin@demo.local", password, "Sam Admin", "admin@demo.local", adminEmployee, Set.of(Role.SYSTEM_ADMIN)));

            Absence requested = new Absence(lena, AbsenceType.VACATION, LocalDate.now().plusDays(8), LocalDate.now().plusDays(12), "Spring break");
            Absence approved = new Absence(noah, AbsenceType.REMOTE_WORK, LocalDate.now().minusDays(2), LocalDate.now().plusDays(1), "Focus week");
            approved.setStatus(AbsenceStatus.APPROVED);
            approved.setReviewer(managerUser);
            approved.setDecisionComment("Approved for planned delivery work");
            approved.setDecidedAt(Instant.now().minusSeconds(86_400));
            absenceRepository.saveAll(List.of(requested, approved));

            LocalDate today = LocalDate.now();
            timeEntryRepository.saveAll(List.of(
                new TimeEntry(lena, today.minusDays(2), LocalTime.of(9, 0), LocalTime.of(17, 30), 45, "Feature implementation"),
                new TimeEntry(lena, today.minusDays(1), LocalTime.of(9, 15), LocalTime.of(18, 0), 60, "Review and refinement"),
                new TimeEntry(noah, today.minusDays(1), LocalTime.of(8, 45), LocalTime.of(17, 15), 45, "API work"),
                new TimeEntry(martin, today.minusDays(1), LocalTime.of(9, 0), LocalTime.of(18, 15), 45, "Planning and one-to-ones")
            ));

            documentRepository.saveAll(List.of(
                new DocumentRecord(lena, DocumentCategory.CONTRACT, "Employment contract", "DOC-1002-CON", LocalDate.now().minusYears(1), null, "Signed contract metadata", hrUser),
                new DocumentRecord(lena, DocumentCategory.CERTIFICATE, "First aid certificate", "CERT-FA-1002", LocalDate.now().minusMonths(10), LocalDate.now().plusDays(21), "Renewal needed soon", hrUser),
                new DocumentRecord(noah, DocumentCategory.POLICY, "Security policy acknowledgement", "POL-SEC-1003", LocalDate.now().minusMonths(3), null, "Accepted policy", hrUser),
                new DocumentRecord(elias, DocumentCategory.CONTRACT, "Fixed-term contract", "DOC-1006-CON", LocalDate.now().minusMonths(9), LocalDate.now().plusDays(50), "Fixed-term employment", hrUser)
            ));

            notificationRepository.saveAll(List.of(
                new Notification(managerUser, "Absence approval pending", "Lena Fischer requested vacation", "/absences"),
                new Notification(hrUser, "Certificate expiring", "Lena Fischer has a certificate expiring soon", "/documents"),
                new Notification(adminUser, "Demo data ready", "The local HR workspace has been seeded", "/dashboard")
            ));

            auditService.recordAs("system", "SEED", "DemoData", "initial", "Seeded local departments, teams, employees, users and sample workflows");
        }

        private Employee employee(String employeeId,
                                  String firstName,
                                  String lastName,
                                  String workEmail,
                                  String personalEmail,
                                  String jobTitle,
                                  Department department,
                                  Team team,
                                  Employee manager,
                                  EmploymentType employmentType,
                                  String location,
                                  EmployeeStatus status) {
            Employee employee = new Employee();
            employee.setEmployeeId(employeeId);
            employee.setFirstName(firstName);
            employee.setLastName(lastName);
            employee.setWorkEmail(workEmail);
            employee.setPersonalEmail(personalEmail);
            employee.setPhone("+49 30 555 " + employeeId.substring(employeeId.length() - 4));
            employee.setAddress(personalEmail == null ? null : "Demo Street 12, 10115 Berlin");
            employee.setBirthDate(personalEmail == null ? null : LocalDate.of(1990, 4, 12));
            employee.setNationality(personalEmail == null ? null : "German");
            employee.setStartDate(LocalDate.now().minusMonths(14));
            employee.setDepartment(department);
            employee.setTeam(team);
            employee.setManager(manager);
            employee.setJobTitle(jobTitle);
            employee.setEmploymentType(employmentType);
            employee.setWeeklyWorkingHours(employmentType == EmploymentType.PART_TIME ? BigDecimal.valueOf(28) : BigDecimal.valueOf(40));
            employee.setOfficeLocation(location);
            employee.setStatus(status);
            return employee;
        }
    }
}
