package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Comment.CommentLastRead;
import com.personalproject.suiteteam.Team.TeamRepository;
import com.personalproject.suiteteam.User.UserRepository;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatLastReadService {
    private final ChatLastReadRepository chatLastReadRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    @Transactional
    public ChatLastRead markAsRead(String email, Integer taskId){
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("No user found"));

        ChatLastRead chatLastRead = chatLastReadRepository.findByUserIdAndTeamId(user.getId(), taskId)
                .orElseThrow(() -> new EntityNotFoundException("No Last read found"));

        chatLastRead.setLastReadAt(LocalDateTime.now());

        return chatLastReadRepository.save(chatLastRead);
    }

    @Transactional
    public Map<Integer, Long> getUnreadCountsForTeams(List<Integer> teamIds, String email) {
        if (teamIds == null || teamIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("No user found"));

        List<Integer> distinctTeamIds = teamIds.stream().distinct().toList();
        List<ChatLastRead> lastReads = new ArrayList<>(distinctTeamIds.size());

        for (Integer teamId : distinctTeamIds) {
            ChatLastRead lastRead = chatLastReadRepository.findByUserIdAndTeamId(user.getId(), teamId)
                    .orElseGet(() -> chatLastReadRepository.save(
                            ChatLastRead.builder()
                                    .user(user)
                                    .team(teamRepository.getReferenceById(teamId))
                                    .lastReadAt(LocalDateTime.now())
                                    .build()
                    ));
            lastReads.add(lastRead);
        }

        Integer[] teamIdArray = distinctTeamIds.toArray(Integer[]::new);
        java.sql.Timestamp[] lastReadAtArray = lastReads.stream()
                .map(lr -> java.sql.Timestamp.valueOf(lr.getLastReadAt()))
                .toArray(java.sql.Timestamp[]::new);

        Map<Integer, Long> unreadCounts = new HashMap<>();
        chatMessageRepository.countUnreadWithTimestamps(teamIdArray, lastReadAtArray, email)
        .forEach(row -> unreadCounts.put(row.getTeamId(), row.getUnreadCount()));

        for (Integer teamId : distinctTeamIds) {
            unreadCounts.putIfAbsent(teamId, 0L);
        }

        return unreadCounts;
    }
}
