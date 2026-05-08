package com.example.hrm.repository;

import com.example.hrm.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByDepartmentIdOrderByName(Long departmentId);

    @Query("select t from Team t left join fetch t.department left join fetch t.manager order by t.name")
    List<Team> findAllForOverview();
}
