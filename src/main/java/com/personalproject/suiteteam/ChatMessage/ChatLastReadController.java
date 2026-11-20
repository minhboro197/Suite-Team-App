package com.personalproject.suiteteam.ChatMessage;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/read")
@RequiredArgsConstructor
public class ChatLastReadController {
    private final ChatLastReadService chatLastReadService;


    @PutMapping("/mark")
    public ResponseEntity<?> markCommentAsRead(
            @RequestParam(defaultValue = "") Integer teamId,
            Principal currentUser
    ){
        try{
            chatLastReadService.markAsRead(currentUser.getName(), teamId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread-counts")
    public ResponseEntity<?> getUnreadCountsForTeams(
            @RequestParam(defaultValue = "") List<Integer> teamIds,
            Principal currentUser
    ) {
        try {
            Map<Integer, Long> unreadCounts = chatLastReadService.getUnreadCountsForTeams(
                    teamIds,
                    currentUser.getName()
            );
            return ResponseEntity.ok(unreadCounts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
