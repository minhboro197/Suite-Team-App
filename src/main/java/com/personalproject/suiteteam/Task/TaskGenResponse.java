package com.personalproject.suiteteam.Task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskGenResponse {
    private String assigned_to;
    private String title;
    private String description;
    private Task.TaskPriority taskPriority;
}
