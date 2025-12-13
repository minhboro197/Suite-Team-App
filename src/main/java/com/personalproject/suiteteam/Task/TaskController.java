package com.personalproject.suiteteam.Task;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.personalproject.suiteteam.ChatMessage.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {
    @Value("${app.api-key}")
    private String apiKey;

    @Value("${app.prompt-config}")
    private String promptConfig;

    private final TaskService taskService;
    private final SimpMessageSendingOperations messageTemplate;

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskResponseDto>> getTasksByProject(@PathVariable Integer projectId) {
        return ResponseEntity.ok(taskService.getAllTaskByProject(projectId));
    }

    //@GetMapping("/assignee/{userId}")
    //public ResponseEntity<List<Task>> getTasksByAssignee(@PathVariable Integer userId) {
    //    return ResponseEntity.ok(taskService.getTasksForUser(userId));
    //}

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

    @PostMapping("/prompt")
    public ResponseEntity<List<TaskGenResponse>> promptTest(@RequestBody TaskGenRequestDto taskGenRequestDto){

        Client client = Client.builder().apiKey(apiKey).build();


        GenerateContentConfig config =
                GenerateContentConfig.builder()
                        .responseMimeType("application/json")
                        .systemInstruction(
                                Content.fromParts(Part.fromText(promptConfig)))

                        .build();

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.0-flash",
                        taskGenRequestDto.getPrompt(),
                        config);

        Map<String, String> emailLookUp = taskGenRequestDto.getUserMeta().stream()
                .flatMap(map -> map.entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));;

        ObjectMapper mapper = new ObjectMapper();
        try{
            List<TaskGenResponse> taskGenResponseList = mapper.readValue(response.text(), new TypeReference<List<TaskGenResponse>>(){});

            taskGenResponseList.forEach(t -> t.setAssignedTo(emailLookUp.get(t.getAssignedTo().toLowerCase())));
            taskGenResponseList.forEach(t -> System.out.println(t.toString()));
            return ResponseEntity.ok(taskGenResponseList);
        }catch (Exception e){
            e.printStackTrace();
        }
        return ResponseEntity.status(500).build();
    }
}
