package com.personalproject.suiteteam.ChatMessage;

import com.personalproject.suiteteam.Kafka.MessageConsumer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {
    private final KafkaTemplate<String, ChatMessage> kafkaTemplate;
    private final SimpMessageSendingOperations messageTemplate;

    @MessageMapping("/chat.sendMessage") // will be sent to this
    public void sendMessage(@Payload ChatMessage chatMessage, Principal principal){
        chatMessage.setSender(principal.getName());
        chatMessage.setSentAt(LocalDateTime.now());
        kafkaTemplate.send("message-queue", chatMessage);
    }

    @MessageMapping("/chat.addUser")
    public void adduser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor, Principal principal){

        var chatMessage2 = ChatMessage.builder()
                .type(MessageType.JOIN)
                .sender(principal.getName())
                .build();
        messageTemplate.convertAndSend("/topic/team/"+ chatMessage.getTeamId(), chatMessage2);
    }
}
