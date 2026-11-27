package com.personalproject.suiteteam.ChatMessage;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String content;
    private String sender;
    private Integer teamId;
    private MessageType type;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}
