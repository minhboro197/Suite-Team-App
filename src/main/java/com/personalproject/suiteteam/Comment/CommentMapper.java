package com.personalproject.suiteteam.Comment;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CommentMapper {

    public CommentResponseDto toDto(Comment comment) {
        if (comment == null) {
            return null;
        }

        return new CommentResponseDto(
                comment.getId(),
                comment.getTask() != null ? comment.getTask().getId() : null,
                comment.getUser() != null ? comment.getUser().getEmail() : null,
                comment.getContent(),
                comment.getCreateAt()
        );
    }

    public List<CommentResponseDto> toDtoList(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return Collections.emptyList();
        }

        return comments.stream()
                .map(this::toDto)
                .toList(); // Use .collect(Collectors.toList()) if on Java 11 or earlier
    }
}
