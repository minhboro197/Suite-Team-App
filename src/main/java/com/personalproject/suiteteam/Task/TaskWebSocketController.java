package com.personalproject.suiteteam.Task;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class TaskWebSocketController {
    private final TaskService taskService;
    private final SimpMessageSendingOperations messageTemplate;

    @MessageMapping("/task.StatusUpdate")
    public void taskStatusUpdate(@Payload TaskStatusChangeDto dto){
        String destination = "/topic/" + dto.getProject_id() + "/task";
        try {
            //System.out.println(dto.getProject_id());
            taskService.statusUpdate(dto);
            messageTemplate.convertAndSend(destination,
                    Map.of("taskId", dto.getTask_id(),
                            "status", dto.getTask_status(),
                            "message", "Task updated successfully"));
        } catch (Exception e) {
            System.err.println("Error updating task status: " + e.getMessage());
            messageTemplate.convertAndSend(destination,
                    Map.of("taskId", dto.getTask_id(),
                            "status", "failed",
                            "message", e.getMessage()));
        }
    }

    @MessageMapping("/task.NewComment")
    public void newCommentPublish(@Payload TaskStatusChangeDto dto){
        System.out.println("asdfasdfsa");
        String destination = "/topic/" + dto.getProject_id() + "/task";
        try {
            messageTemplate.convertAndSend(destination,
                    Map.of("taskId", dto.getTask_id(),
                            "status", "comment",
                            "message", "New Comment"));
        } catch (Exception e) {
            System.err.println("Error updating task status: " + e.getMessage());
            messageTemplate.convertAndSend(destination,
                    Map.of("taskId", dto.getTask_id(),
                            "status", "failed",
                            "message", e.getMessage()));
        }
    }
}
