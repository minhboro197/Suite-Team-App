package com.personalproject.suiteteam.Kafka;

import com.personalproject.suiteteam.ChatMessage.ChatMessage;
import com.personalproject.suiteteam.ChatMessage.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageConsumer {
    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ChatMessageService chatMessageService;

    @KafkaListener(topics = "message-queue", groupId = "broadcast-group")
    public void broadCastHandler(ChatMessage chatMessage) {
        //System.out.println("helo");
        String destination = "/topic/team/" + chatMessage.getTeamId();
        messagingTemplate.convertAndSend(destination,chatMessage);
    }

//    @KafkaListener(topics = "message-queue", groupId = "persist-group")
//    public void persistHandler(ChatMessage chatMessage){
//        String cacheKey = "chat:messages:" + chatMessage.getTeamId();
//        Long listCacheSize = redisTemplate.opsForList().size(cacheKey);
//
//        if(listCacheSize != null && listCacheSize >= 10){
//            List<Object> objects =  redisTemplate.opsForList().rightPop(cacheKey, 10);
//            if (objects != null && !objects.isEmpty()){
//                List<ChatMessage> messages = objects.stream()
//                        .map(o -> (ChatMessage) o)
//                        .toList();
//                chatMessageService.saveAll(messages);
//                System.out.println("Saving all messages");
//            }
//        }
//        redisTemplate.opsForList().rightPush(cacheKey,chatMessage);
//        System.out.println("caching a message");
//    }
    @KafkaListener(topics = "message-queue", groupId = "persist-group",
            containerFactory = "batchFactory")
    public void persist(List<ChatMessage> messages, Acknowledgment ack) {
        chatMessageService.saveAll(messages);
        ack.acknowledge();                     // move the bookmark only after the DB commit
    }
}
