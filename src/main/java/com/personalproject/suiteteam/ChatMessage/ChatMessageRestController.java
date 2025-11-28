package com.personalproject.suiteteam.ChatMessage;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageRestController {
    private final ChatMessageService chatMessageService;

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getAllMessagesForTeam(@RequestParam Integer teamId){
        return ResponseEntity.ok(chatMessageService.getAllMessagesForTeam(teamId));
    }

    @GetMapping("/presignedUpload")
    public ResponseEntity<String> getPresignedUploadUrl(){
        return ResponseEntity.ok(chatMessageService.generatePresignedUploadUrl("suiteteam", "chat/file.png",30));
    }
}
