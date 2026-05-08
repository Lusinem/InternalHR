package com.example.hrm.repository;

import com.example.hrm.domain.DocumentCategory;
import com.example.hrm.domain.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, Long> {
    List<DocumentRecord> findByEmployeeIdOrderByCategoryAscTitleAsc(Long employeeId);
    boolean existsByEmployeeIdAndCategory(Long employeeId, DocumentCategory category);

    @Query("""
        select d from DocumentRecord d
        left join fetch d.employee e
        left join fetch e.department
        where (:employeeId is null or e.id = :employeeId)
        and (:category is null or d.category = :category)
        order by d.expiryDate asc nulls last, d.createdAt desc
        """)
    List<DocumentRecord> search(@Param("employeeId") Long employeeId, @Param("category") DocumentCategory category);

    @Query("""
        select d from DocumentRecord d
        left join fetch d.employee e
        where d.expiryDate is not null and d.expiryDate <= :date
        order by d.expiryDate asc
        """)
    List<DocumentRecord> findExpiredOrExpiring(@Param("date") LocalDate date);

    @Query("""
        select e.id, e.firstName, e.lastName, e.employeeId
        from Employee e
        where e.status = com.example.hrm.domain.EmployeeStatus.ACTIVE
        and not exists (
          select d.id from DocumentRecord d
          where d.employee = e and d.category in :requiredCategories
        )
        order by e.lastName, e.firstName
        """)
    List<Object[]> findEmployeesMissingAnyRequired(@Param("requiredCategories") Collection<DocumentCategory> requiredCategories);
}
