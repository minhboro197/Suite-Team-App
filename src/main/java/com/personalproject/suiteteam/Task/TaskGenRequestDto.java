package com.personalproject.suiteteam.Task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskGenRequestDto {
    private String prompt;
    private List<Map<String,String>> userMeta;
}
