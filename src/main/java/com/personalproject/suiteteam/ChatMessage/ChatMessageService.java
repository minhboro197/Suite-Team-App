package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;
    private final TeamRepository teamRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public ChatMessage save(ChatMessage chatMessage){
        // Check team exists
        Team team = teamRepository.findById(chatMessage.getTeamId())
                .orElseThrow(() -> new IllegalArgumentException("Team not found with id: " + chatMessage.getTeamId()));
        return chatMessageRepository.save(chatMessage);

    }
    public List<ChatMessage> saveAll(List<ChatMessage> chatMessages){
        return chatMessageRepository.saveAll(chatMessages);
    }
    public List<ChatMessage> getAllMessagesForTeam(Integer teamId){
        List<ChatMessage> chatMessages = chatMessageRepository.findAllByTeamIdOrderBySentAt(teamId);
        String cacheKey = "chat:messages:" + teamId;
        List<Object> objects = redisTemplate.opsForList().range(cacheKey,0,-1);
        if (objects != null && !objects.isEmpty()) {
            List<ChatMessage> messages = objects.stream()
                    .map(o -> (ChatMessage) o)
                    .toList();
            chatMessages.addAll(messages);
        }
        return chatMessages;
    }
}
