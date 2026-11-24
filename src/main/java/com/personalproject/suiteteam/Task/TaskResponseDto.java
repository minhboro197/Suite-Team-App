package com.personalproject.suiteteam.Task;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponseDto {
    private Integer id;
    private Integer project_id;
    private String projectName;

    private Integer teamId;
    private String teamName;

    private Integer assignedToId;
    private String assignedToEmail;
    private String assignedToRole;

    private String title;
    private String description;
    private Task.TaskStatus taskStatus;
    private Task.TaskPriority taskPriority;
    private Long unreadCount;

    private LocalDate startTime;
    private LocalDate endTime;
}
