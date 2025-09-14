package com.personalproject.suiteteam.Service;

import com.personalproject.suiteteam.Model.Comment;
import com.personalproject.suiteteam.Model.Task;
import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Repository.CommentRepository;
import com.personalproject.suiteteam.Repository.TaskRepository;
import com.personalproject.suiteteam.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public Comment addComment(Integer taskId, Integer userId, String content){
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Users user = userRepository.findById(userId)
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
