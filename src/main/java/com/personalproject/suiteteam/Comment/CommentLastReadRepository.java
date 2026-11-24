package com.personalproject.suiteteam.Comment;

import com.personalproject.suiteteam.ChatMessage.ChatLastRead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CommentLastReadRepository extends JpaRepository<CommentLastRead, Integer> {
    Optional<CommentLastRead> findByUserIdAndTaskId(Integer userId, Integer taskId);
    List<CommentLastRead> findByUserIdAndTaskIdIn(Integer userId, Collection<Integer> taskIds);
}
