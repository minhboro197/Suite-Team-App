package com.personalproject.suiteteam.ChatMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    List<ChatMessage> findAllByTeamIdOrderBySentAt(Integer teamId);

    interface TeamUnreadCount {
        Integer getTeamId();
        Long getUnreadCount();
    }

    long countByTeamIdAndSentAtAfterAndSenderNot(Integer teamId, LocalDateTime lastReadAt, String sender);

    long countByTeamIdAndSenderNot(Integer teamId, String sender);

    @Query(value = """
    SELECT m.team_id AS teamId, COUNT(m.id) AS unreadCount
    FROM messages m
    JOIN unnest(CAST(:teamIds AS int[]), CAST(:lastReadAts AS timestamp[])) AS t(team_id, last_read_at)
        ON m.team_id = t.team_id
    WHERE m.sender <> :username
      AND m.sent_at > t.last_read_at
    GROUP BY m.team_id
""", nativeQuery = true)
    List<TeamUnreadCount> countUnreadWithTimestamps(
            @Param("teamIds") Integer[] teamIds,
            @Param("lastReadAts") java.sql.Timestamp[] lastReadAts,
            @Param("username") String username
    );
}
