package com.personalproject.suiteteam.Task;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class TaskWebSocketController {
    private final TaskService taskService;
    @MessageMapping("/task.StatusUpdate")
    public void taskStatusUpdate(@Payload TaskStatusChangeDto taskStatusChangeDto){
        taskService.statusUpdate(taskStatusChangeDto);
    }
}
