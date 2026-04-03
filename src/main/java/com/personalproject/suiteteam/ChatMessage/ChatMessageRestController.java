package com.personalproject.suiteteam.ChatMessage;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageRestController {
    private final ChatMessageService chatMessageService;

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getAllMessagesForTeam(@RequestParam Integer teamId){
        System.out.println("fetching"+ teamId);
        return ResponseEntity.ok(chatMessageService.getAllMessagesForTeam(teamId));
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
}
