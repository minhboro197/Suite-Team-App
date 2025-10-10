package com.personalproject.suiteteam.Dto;

import com.personalproject.suiteteam.Model.Task;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskStatusChangeDto {
    private Integer project_id;
    private Integer task_id;
    private Task.TaskStatus task_status;
}
