package com.personalproject.suiteteam.Comment;

import lombok.Data;

@Data
public class CommentRequestDto {
    Integer taskId;
    String content;
}
