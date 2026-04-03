package com.personalproject.suiteteam.Project.dto;

import lombok.Data;

import java.util.List;

@Data
public class TeamDto {
    private String name;
    private List<TeamMemberImportDto> members;
}
