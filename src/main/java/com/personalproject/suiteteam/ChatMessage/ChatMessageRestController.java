package com.personalproject.suiteteam.ChatMessage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.personalproject.suiteteam.RateLimit.RateLimited;
import com.personalproject.suiteteam.Task.TaskGenRequestDto;
import com.personalproject.suiteteam.Task.TaskGenResponse;
import com.personalproject.suiteteam.Team.TeamListDto;
import com.personalproject.suiteteam.Team.TeamService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageRestController {
    @Value("${app.api-key2}")
    private String apiKey;

    @Value("${app.prompt-config2}")
    private String promptConfig;

    private final ChatMessageService chatMessageService;
    private final TeamService teamService;

    @GetMapping
    public ResponseEntity<?> getAllMessagesForTeam(@RequestParam Integer teamId){
        //System.out.println("fetching"+ teamId);
        try {
            List<ChatMessage> messages = chatMessageService.getAllMessagesForTeam(teamId);
            return ResponseEntity.ok(messages);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/presignedUpload")
    public ResponseEntity<String> getPresignedUploadUrl(@RequestBody PresignedUploadRequestDto presignedUploadRequestDto){
        return ResponseEntity.ok(chatMessageService.generatePresignedUploadUrl("suiteteam", presignedUploadRequestDto.getFileName(), 30));
    }
    @PostMapping("/getpresignedobject")
    public ResponseEntity<String> getPresignedObject(@RequestBody GetPresignedObject getPresignedObject){
        return ResponseEntity.ok(chatMessageService.presignedGetObject("suiteteam", getPresignedObject.getFileName(),30));

    }

    @PostMapping("/getallfrombucket")
    public ResponseEntity<List<FileDetails>> getAllFromBucket(@RequestBody FileRequestDto fileRequestDto){
        return ResponseEntity.ok(chatMessageService.getPresignedUrlToListObject(fileRequestDto));
    }
    @GetMapping("/test-rate")
    @RateLimited(capacity = 1, seconds = 60)
    public ResponseEntity<?> testRateLimit (){
        System.out.println("ok");
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sumchat")
    public ResponseEntity<?> promptTest(@RequestBody List<ChatMessage> chatMessages){
        try{
            Client client = Client.builder().apiKey(apiKey).build();

            GenerateContentConfig config =
                    GenerateContentConfig.builder()
                            .responseMimeType("application/json")
                            .systemInstruction(
                                    Content.fromParts(Part.fromText(promptConfig)))

                            .build();
            // Stateless by default
            GenerateContentResponse response =
                    client.models.generateContent(
                            "gemini-3.5-flash-lite",
                            chatMessages.toString(),
                            config);


            ObjectMapper mapper = new ObjectMapper();

            String rawText = response.text();

            String summary = mapper.readTree(rawText)
                    .path("summary")
                    .asText();
            //System.out.println(summary);
            return ResponseEntity.ok(summary);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getCause().getMessage());
        }
    }

}
