package com.example.hrm.repository;

import com.example.hrm.domain.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {
    Optional<TimeEntry> findByEmployeeIdAndEntryDate(Long employeeId, LocalDate entryDate);

    @Query("""
        select t from TimeEntry t
        left join fetch t.employee e
        where e.id = :employeeId and t.entryDate between :from and :to
        order by t.entryDate asc
        """)
    List<TimeEntry> findMonthlyForEmployee(@Param("employeeId") Long employeeId,
                                           @Param("from") LocalDate from,
                                           @Param("to") LocalDate to);

    @Query("""
        select t from TimeEntry t
        left join fetch t.employee e
        left join fetch e.team
        where e.manager.id = :managerId and t.entryDate between :from and :to
        order by e.lastName, e.firstName, t.entryDate
        """)
    List<TimeEntry> findMonthlyForManagerTeam(@Param("managerId") Long managerId,
                                              @Param("from") LocalDate from,
                                              @Param("to") LocalDate to);

    @Query("""
        select t from TimeEntry t
        left join fetch t.employee e
        left join fetch e.team
        where t.entryDate between :from and :to
        order by e.lastName, e.firstName, t.entryDate
        """)
    List<TimeEntry> findMonthlyAll(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
