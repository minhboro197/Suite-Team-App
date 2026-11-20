package com.personalproject.suiteteam.Comment;

import com.personalproject.suiteteam.Task.TaskRepository;
import com.personalproject.suiteteam.User.UserRepository;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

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
            return Collections.emptyMap();
        }

        Users user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("No user found"));

        List<Integer> distinctTaskIds = taskIds.stream().distinct().toList();
        List<CommentLastRead> lastReads = new ArrayList<>(distinctTaskIds.size());

        for (Integer taskId : distinctTaskIds) {
            CommentLastRead lastRead = commentLastReadRepository.findByUserIdAndTaskId(user.getId(), taskId)
                    .orElseGet(() -> commentLastReadRepository.save(
                            CommentLastRead.builder()
                                    .user(user)
                                    .task(taskRepository.getReferenceById(taskId))
                                    .lastReadAt(LocalDateTime.now())
                                    .build()
                    ));
            lastReads.add(lastRead);
        }

        Integer[] taskIdArray = distinctTaskIds.toArray(Integer[]::new);
        java.sql.Timestamp[] lastReadAtArray = lastReads.stream()
                .map(lr -> java.sql.Timestamp.valueOf(lr.getLastReadAt()))
                .toArray(java.sql.Timestamp[]::new);

        Map<Integer, Long> unreadCounts = new HashMap<>();
        commentRepository.countUnreadWithTimestamps(taskIdArray, lastReadAtArray, user.getId())
        .forEach(row -> unreadCounts.put(row.getTaskId(), row.getUnreadCount()));
        //System.out.println(check);
        for (Integer taskId : distinctTaskIds) {
            unreadCounts.putIfAbsent(taskId, 0L);
        }

        return unreadCounts;
    }
}
