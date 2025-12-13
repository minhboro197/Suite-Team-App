package com.personalproject.suiteteam.Task;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequestDto {
    private Integer project_id;
    private Integer team_id;
    private Integer taskId;
    private Integer assigned_to;

    private String title;
    private String description;
    private Task.TaskStatus taskStatus;
    private Task.TaskPriority taskPriority;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate startTime;
    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate endTime;
}
