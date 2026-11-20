package com.personalproject.suiteteam.Comment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment-read")
@RequiredArgsConstructor
public class CommentLastReadController {
    private final CommentLastReadService commentLastReadService;

    @PutMapping("/mark")
    public ResponseEntity<?> markCommentAsRead(
            @RequestParam(defaultValue = "") Integer taskId,
            Principal currentUser
    ){
        try{
            commentLastReadService.markAsRead(currentUser.getName(), taskId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread-counts")
    public ResponseEntity<?> getUnreadCountsForTeams(
            @RequestParam(defaultValue = "") List<Integer> taskIds,
            Principal currentUser
    ) {
        try{
            Map<Integer, Long> unreadCounts = commentLastReadService.getUnreadCountsForTasks(
                    currentUser.getName(),
                    taskIds
            );
            return ResponseEntity.ok(unreadCounts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
