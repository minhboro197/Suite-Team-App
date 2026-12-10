package com.personalproject.suiteteam.Config;

import com.personalproject.suiteteam.ChatMessage.ChatMessage;
import com.personalproject.suiteteam.ChatMessage.MessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final SimpMessageSendingOperations messageTemplate;

    @EventListener // listen to any event with this tag
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event){
        try {
            //System.out.println(event.toString());
            StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
            String username = String.valueOf(headerAccessor.getSessionAttributes().get("username"));
            if (username != null){
               //log.info("User disconnected: {}", username);
               var chatMessage = ChatMessage.builder()
                       .type(MessageType.LEAVE)
                       .sender(username)
                       .build();
                messageTemplate.convertAndSend("/topic/public", chatMessage);
        }
        } catch (Exception e) {
            log.error("Failed to process disconnect for session: " + event.getSessionId(), e);
        }
    }
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        if(headerAccessor.getSessionAttributes() != null){
            String username = Objects.requireNonNull(headerAccessor.getSessionAttributes()).get("username").toString();
            String teamId = Objects.requireNonNull(headerAccessor.getSessionAttributes()).get("teamId").toString();

            if (username != null){
                log.info("User connected: {}", username);
                var chatMessage = ChatMessage.builder()
                        .type(MessageType.JOIN)
                        .sender(username)
                        .build();
                messageTemplate.convertAndSend("/topic/team/"+ teamId, chatMessage);
            }
        }
    }
}
