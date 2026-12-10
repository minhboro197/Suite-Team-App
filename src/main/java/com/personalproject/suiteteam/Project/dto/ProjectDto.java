package com.personalproject.suiteteam.Project.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ProjectDto {
    private Integer id;
    private String theme = "1";
    @NotBlank(message = "Project name cannot be empty")
    private String name;
    @NotBlank(message = "Description cannnot be empty")
    private String description;
    @NotBlank(message = "email is required")
    private String email;
    private List<TeamDto> teams;
}
