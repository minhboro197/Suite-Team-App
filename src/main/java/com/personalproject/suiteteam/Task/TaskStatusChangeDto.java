package com.personalproject.suiteteam.Task;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class TaskStatusChangeDto {
    private Integer project_id;
    private Integer task_id;
    private Task.TaskStatus task_status;
}
