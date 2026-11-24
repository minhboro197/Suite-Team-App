package com.personalproject.suiteteam.Comment;

import com.personalproject.suiteteam.Task.TaskRepository;
import com.personalproject.suiteteam.User.UserRepository;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.hibernate.internal.util.collections.ArrayHelper.forEach;

@Service
@RequiredArgsConstructor
public class CommentLastReadService {
    private final CommentLastReadRepository commentLastReadRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    @Transactional
    public CommentLastRead markAsRead(String email, Integer taskId){
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("No user found"));

        CommentLastRead commentLastRead = commentLastReadRepository.findByUserIdAndTaskId(user.getId(), taskId)
                .orElseThrow(() -> new EntityNotFoundException("No Last read found"));

        commentLastRead.setLastReadAt(LocalDateTime.now());

        return commentLastReadRepository.save(commentLastRead);
    }

    @Transactional
    public Map<Integer, Long> getUnreadCountsForTasks(String email, List<Integer> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return Map.of();
        }

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("No user found for email: " + email));

        List<Integer> distinctTaskIds = taskIds.stream().distinct().toList();

        // 1 query: all existing last-read rows
        Map<Integer, LocalDateTime> lastReadByTask = commentLastReadRepository
                .findByUserIdAndTaskIdIn(user.getId(), distinctTaskIds).stream()
                .collect(Collectors.toMap(lr -> lr.getTask().getId(), CommentLastRead::getLastReadAt));

        // 1 batched insert: only the missing ones (proxies, no SELECT)
        LocalDateTime now = LocalDateTime.now();
        List<CommentLastRead> missing = distinctTaskIds.stream()
                .filter(id -> !lastReadByTask.containsKey(id))
                .map(id -> CommentLastRead.builder()
                        .user(user)
                        .task(taskRepository.getReferenceById(id))
                        .lastReadAt(now)
                        .build())
                .toList();
        if (!missing.isEmpty()) {
            commentLastReadRepository.saveAll(missing);
        }

        // Newly created rows have lastReadAt = now, so their unread count is 0.
        // Only count for tasks that already had a row.
        Map<Integer, Long> result = new HashMap<>();
        distinctTaskIds.forEach(id -> result.put(id, 0L));

        if (!lastReadByTask.isEmpty()) {
            // Build both arrays from the same entries so they stay index-aligned
            List<Map.Entry<Integer, LocalDateTime>> entries = List.copyOf(lastReadByTask.entrySet());
            Integer[] ids = entries.stream().map(Map.Entry::getKey).toArray(Integer[]::new);
            Timestamp[] times = entries.stream()
                    .map(e -> Timestamp.valueOf(e.getValue()))
                    .toArray(Timestamp[]::new);

            commentRepository.countUnreadWithTimestamps(ids, times, user.getId())
                    .forEach(row -> result.put(row.getTaskId(), row.getUnreadCount()));
        }

        return result;
    }
}
