package com.example.hrm.repository;

import com.example.hrm.domain.Absence;
import com.example.hrm.domain.AbsenceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface AbsenceRepository extends JpaRepository<Absence, Long> {
    List<Absence> findByEmployeeIdOrderByStartDateDesc(Long employeeId);
    long countByStatus(AbsenceStatus status);

    @Query("""
        select a from Absence a
        left join fetch a.employee e
        left join fetch e.department
        left join fetch e.team
        left join fetch a.reviewer
        where (:employeeId is null or e.id = :employeeId)
        and (:status is null or a.status = :status)
        and (:from is null or a.endDate >= :from)
        and (:to is null or a.startDate <= :to)
        order by a.startDate desc
        """)
    List<Absence> search(@Param("employeeId") Long employeeId,
                         @Param("status") AbsenceStatus status,
                         @Param("from") LocalDate from,
                         @Param("to") LocalDate to);

    @Query("""
        select count(a) > 0 from Absence a
        where a.employee.id = :employeeId
        and a.status in :statuses
        and a.startDate <= :endDate
        and a.endDate >= :startDate
        """)
    boolean existsOverlapping(@Param("employeeId") Long employeeId,
                              @Param("statuses") Collection<AbsenceStatus> statuses,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    @Query("""
        select a from Absence a
        left join fetch a.employee e
        left join fetch e.team
        where e.manager.id = :managerId
        and (:from is null or a.endDate >= :from)
        and (:to is null or a.startDate <= :to)
        order by a.startDate asc
        """)
    List<Absence> findForManagerTeam(@Param("managerId") Long managerId,
                                     @Param("from") LocalDate from,
                                     @Param("to") LocalDate to);

    @Query("""
        select count(a) from Absence a
        where a.status = com.example.hrm.domain.AbsenceStatus.APPROVED
        and a.startDate <= :monthEnd and a.endDate >= :monthStart
        """)
    long countApprovedOverlappingMonth(@Param("monthStart") LocalDate monthStart, @Param("monthEnd") LocalDate monthEnd);
}
