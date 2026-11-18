package com.personalproject.suiteteam.Comment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    private final CommentMapper commentMapper;
    @PostMapping("/task")
    public ResponseEntity<?> addComment(
            @RequestBody CommentRequestDto commentRequestDto,
            Principal user
    ){
        try {
            commentService.addComment(commentRequestDto.getTaskId(), user.getName(), commentRequestDto.getContent());
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<CommentResponseDto>> getCommentsForTask(@PathVariable Integer taskId) {
        return ResponseEntity.ok(commentMapper.toDtoList(commentService.getCommentsForTask(taskId)));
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
