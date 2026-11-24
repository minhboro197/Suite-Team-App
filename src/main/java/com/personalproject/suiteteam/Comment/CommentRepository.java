package com.personalproject.suiteteam.Comment;

import com.personalproject.suiteteam.ChatMessage.ChatMessageRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment,Integer> {
    List<Comment> findByTaskId(Integer taskId);
    List<Comment> findByUserId(Integer userId);

    interface CommentUnreadCount {
        Integer getTaskId();
        Long getUnreadCount();
    }

    @Query(value = """
    SELECT c.task_id AS taskId, COUNT(c.id) AS unreadCount
    FROM comment c
    JOIN unnest(CAST(:taskIds AS int[]), CAST(:lastReadAts AS timestamp[])) AS t(task_id, last_read_at)
        ON c.task_id = t.task_id
    WHERE c.user_id <> :userId
      AND c.create_at > t.last_read_at
    GROUP BY c.task_id
""", nativeQuery = true)
    List<CommentUnreadCount> countUnreadWithTimestamps(
            @Param("taskIds") Integer[] taskIds,
            @Param("lastReadAts") java.sql.Timestamp[] lastReadAts,
            @Param("userId") int userId
    );
}
