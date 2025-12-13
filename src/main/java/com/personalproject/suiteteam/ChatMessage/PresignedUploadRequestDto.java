package com.personalproject.suiteteam.ChatMessage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PresignedUploadRequestDto {
    private String fileName;
    private String fileType;
}
