package com.example.hrm.mapper;

import com.example.hrm.domain.Department;
import com.example.hrm.domain.Team;
import com.example.hrm.dto.OrgDtos;
import org.springframework.stereotype.Component;

@Component
public class OrgMapper {
    public OrgDtos.DepartmentResponse toDepartment(Department department) {
        return new OrgDtos.DepartmentResponse(department.getId(), department.getName(), department.getDescription());
    }

    public OrgDtos.TeamResponse toTeam(Team team, int memberCount) {
        return new OrgDtos.TeamResponse(
            team.getId(),
            team.getName(),
            team.getDescription(),
            team.getDepartment() == null ? null : team.getDepartment().getId(),
            team.getDepartment() == null ? null : team.getDepartment().getName(),
            team.getManager() == null ? null : team.getManager().getId(),
            team.getManager() == null ? null : team.getManager().getFullName(),
            memberCount
        );
    }
}
