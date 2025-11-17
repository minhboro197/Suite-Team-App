package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Kafka.MessageConsumer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {
    private final KafkaTemplate<String, ChatMessage> kafkaTemplate;

    @MessageMapping("/chat.sendMessage") // will be sent to this
    public void sendMessage(@Payload ChatMessage chatMessage){
        chatMessage.setSentAt(LocalDateTime.now());
        kafkaTemplate.send("message-queue", chatMessage);
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage adduser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor){
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        return chatMessage;
    }
}
