package com.personalproject.suiteteam.Dto;

import com.personalproject.suiteteam.Model.Task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequestDto {
    private String title;
    private String description;
    private Integer assigned_to;
    private Integer project_id;

    private Task.TaskStatus taskStatus;
    private Task.TaskPriority taskPriority;
}
