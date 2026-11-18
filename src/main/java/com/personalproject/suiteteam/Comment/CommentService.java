package com.personalproject.suiteteam.Comment;

import com.personalproject.suiteteam.Task.Task;
import com.personalproject.suiteteam.User.Users;
import com.personalproject.suiteteam.Task.TaskRepository;
import com.personalproject.suiteteam.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public Comment addComment(Integer taskId, String email, String content){
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = Comment.builder()
                .content(content)
                .task(task)
                .user(user)
                .build();

        return commentRepository.save(comment);
    }

    public List<Comment> getCommentsForTask(Integer taskId) {
        return commentRepository.findByTaskId(taskId);
    }

    public List<Comment> getCommentsByUser(Integer userId) {
        return commentRepository.findByUserId(userId);
    }

    public void deleteComment(Integer commentId, Integer userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!(comment.getUser().getId() == userId)) {
            throw new RuntimeException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

}
