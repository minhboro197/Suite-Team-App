package com.personalproject.suiteteam.ChatMessage;

import lombok.Data;

import java.time.Instant;

@Data
public class FileDetails {
    private String name;
    private Instant date;
    private String size;
}
