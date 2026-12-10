package com.personalproject.suiteteam.Task;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.personalproject.suiteteam.ChatMessage.ChatMessage;
import com.personalproject.suiteteam.RateLimit.RateLimited;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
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

//    @GetMapping("/project/{projectId}")
//    public ResponseEntity<List<TaskResponseDto>> getTasksByProject(@PathVariable Integer projectId) {
//        return ResponseEntity.ok(taskService.getAllTaskByProject(projectId));
//    }
    @GetMapping("project/{projectId}/team/{teamId}")
    public ResponseEntity<List<TaskResponseDto>> getTasksByProjectAndTeam(@PathVariable Integer projectId,
                                                                          @PathVariable Integer teamId,
                                                                          Principal currentUser){
        return ResponseEntity.ok(taskService.getAllTaskByProjectAndTeamId(projectId, teamId, currentUser.getName()));
    }


    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody TaskRequestDto task) {
        return ResponseEntity.ok(taskService.createTask(task));
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> bulkCreateTasks(
            @RequestBody @NotEmpty(message = "Task list cannot be empty") List<TaskRequestDto> requests
    ) {
        try{
            List<Task> createdTasks = taskService.bulkCreateTasks(requests);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getCause().getMessage());
        }
    }

    @PutMapping
    public ResponseEntity<Task> updateTask(@RequestBody TaskRequestDto task) {
        return ResponseEntity.ok(taskService.updateTask(task));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer taskId) {
        taskService.deleteTask(taskId);
         return ResponseEntity.noContent().build();
    }

    @RateLimited(capacity = 1, seconds = 18000)
    @PostMapping("/prompt")
    public ResponseEntity<?> promptTest(@RequestBody TaskGenRequestDto taskGenRequestDto){
        try{
        Client client = Client.builder().apiKey(apiKey).build();

        GenerateContentConfig config =
                GenerateContentConfig.builder()
                        .responseMimeType("application/json")
                        .systemInstruction(
                                Content.fromParts(Part.fromText(promptConfig)))

                        .build();

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3.5-flash-lite",
                        taskGenRequestDto.toString(),
                        config);

        Map<String, String> emailLookUp = taskGenRequestDto.getUserMeta().stream()
                .flatMap(map -> map.entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        //System.out.println(response);
        ObjectMapper mapper = new ObjectMapper();

            List<TaskGenResponse> taskGenResponseList = mapper.readValue(response.text(), new TypeReference<List<TaskGenResponse>>(){});

            //taskGenResponseList.forEach(t -> t.setAssigned_to(emailLookUp.get(t.getAssigned_to())));
            //taskGenResponseList.forEach(t -> System.out.println(t.toString()));
            return ResponseEntity.ok(taskGenResponseList);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getCause().getMessage());
        }
    }
}
