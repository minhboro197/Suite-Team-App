package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Team.TeamListDto;
import com.personalproject.suiteteam.Team.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatMessageRestController {
    private final ChatMessageService chatMessageService;
    private final TeamService teamService;

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getAllMessagesForTeam(@RequestParam Integer teamId){
        //System.out.println("fetching"+ teamId);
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

//    // 1. Called once when the page loads (even when chat is minimized)
//    @GetMapping("/unread")
//    public Map<String, Long> getUnreadCounts(Integer projectId, Principal user) {
//        List<TeamListDto> teamList = teamService.getAllTeam(projectId, user.getName());
//
//        Map<String, Long> unreadCounts = new HashMap<>();
//        for (TeamListDto tean : teamList) {
//            long count = messageRepo.countUnreadMessages(
//                    member.getChatId(),
//                    username,
//                    member.getLastReadAt()
//            );
//            if (count > 0) {
//                unreadCounts.put(member.getChatId(), count);
//            }
//        }
//        return unreadCounts; // e.g., { "room1": 3, "room2": 1 }
//    }
//
//    // 2. Called when the user clicks to open or view a chat
//    @PostMapping("/{chatId}/read")
//    public ResponseEntity<Void> markAsRead(
//            @PathVariable String chatId,
//            Principal user) {
//        participantRepo.updateLastReadAt(chatId, user.getUsername(), Instant.now());
//        return ResponseEntity.ok().build();
//    }
//}

}
