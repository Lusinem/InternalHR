package com.example.hrm.repository;

import com.example.hrm.domain.Employee;
import com.example.hrm.domain.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeId(String employeeId);
    Optional<Employee> findByWorkEmailIgnoreCase(String workEmail);
    boolean existsByEmployeeId(String employeeId);
    boolean existsByEmployeeIdAndIdNot(String employeeId, Long id);
    boolean existsByWorkEmailIgnoreCase(String workEmail);
    boolean existsByWorkEmailIgnoreCaseAndIdNot(String workEmail, Long id);
    long countByStatus(EmployeeStatus status);
    List<Employee> findByManagerIdOrderByLastNameAscFirstNameAsc(Long managerId);
    List<Employee> findByTeamIdOrderByLastNameAscFirstNameAsc(Long teamId);

    @Query("""
        select e from Employee e
        left join fetch e.department
        left join fetch e.team
        left join fetch e.manager
        where (:query is null or
          lower(e.employeeId) like :query or
          lower(e.firstName) like :query or
          lower(e.lastName) like :query or
          lower(e.workEmail) like :query or
          lower(e.jobTitle) like :query)
        and (:departmentId is null or e.department.id = :departmentId)
        and (:status is null or e.status = :status)
        order by e.lastName asc, e.firstName asc
        """)
    List<Employee> search(@Param("query") String query,
                          @Param("departmentId") Long departmentId,
                          @Param("status") EmployeeStatus status);

    @Query("""
        select e.department.name, count(e)
        from Employee e
        where e.status = com.example.hrm.domain.EmployeeStatus.ACTIVE and e.department is not null
        group by e.department.name
        order by e.department.name
        """)
    List<Object[]> countActiveByDepartment();

    @Query("""
        select e from Employee e
        left join fetch e.department
        left join fetch e.team
        where e.status = com.example.hrm.domain.EmployeeStatus.ACTIVE
        and e.endDate is not null and e.endDate between :from and :to
        order by e.endDate asc
        """)
    List<Employee> findUpcomingContractEndings(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
        select e from Employee e
        left join fetch e.department
        left join fetch e.team
        where e.status = com.example.hrm.domain.EmployeeStatus.ACTIVE
        and (e.personalEmail is null or e.phone is null or e.address is null or e.birthDate is null or e.nationality is null)
        order by e.lastName asc, e.firstName asc
        """)
    List<Employee> findWithMissingData();
}
