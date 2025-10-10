package com.personalproject.suiteteam.Controller;

import com.personalproject.suiteteam.Dto.TaskRequestDto;
import com.personalproject.suiteteam.Model.Task;
import com.personalproject.suiteteam.Dto.TaskStatusChangeDto;
import com.personalproject.suiteteam.Service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final SimpMessageSendingOperations messageTemplate;

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Integer projectId) {
        return ResponseEntity.ok(taskService.getAllTaskByProject(projectId));
    }

    @GetMapping("/assignee/{userId}")
    public ResponseEntity<List<Task>> getTasksByAssignee(@PathVariable Integer userId) {
        return ResponseEntity.ok(taskService.getTasksForUser(userId));
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody TaskRequestDto task) {
        return ResponseEntity.ok(taskService.createTask(task));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Integer taskId, @RequestBody TaskRequestDto task) {
        return ResponseEntity.ok(taskService.updateTask(taskId, task));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    @MessageMapping("/task.changeStatus")
    public void changeTaskStatus(@Payload TaskStatusChangeDto dto) {
        String destination = "/topic/" + dto.getProject_id() + "/task";
        try {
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

}
