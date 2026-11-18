package com.personalproject.suiteteam.Comment;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentResponseDto {
    private int id;
    private Integer taskId;
    private String userEmail;
    private String content;
    private LocalDateTime createAt;

    public CommentResponseDto() {
    }

    public CommentResponseDto(int id, Integer taskId, String userEmail, String content, LocalDateTime createAt) {
        this.id = id;
        this.taskId = taskId;
        this.userEmail = userEmail;
        this.content = content;
        this.createAt = createAt;
    }
}
