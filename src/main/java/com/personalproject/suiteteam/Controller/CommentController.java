package com.personalproject.suiteteam.Controller;

import com.personalproject.suiteteam.Model.Comment;
import com.personalproject.suiteteam.Service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @PostMapping("task/{taskId}/user/{userId}")
    public ResponseEntity<Comment> addComment(
            @PathVariable Integer taskId,
            @PathVariable Integer userId,
            @RequestBody String content
    ){
        return ResponseEntity.ok(commentService.addComment(taskId,userId,content));
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<Comment>> getCommentsForTask(@PathVariable Integer taskId) {
        return ResponseEntity.ok(commentService.getCommentsForTask(taskId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Comment>> getCommentsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(commentService.getCommentsByUser(userId));
    }

    @DeleteMapping("/{commentId}/user/{userId}")
    public ResponseEntity<String> deleteComment(@PathVariable Integer commentId, @PathVariable Integer userId) {
        commentService.deleteComment(commentId, userId);
        return ResponseEntity.ok("Comment deleted successfully");
    }
    
}
