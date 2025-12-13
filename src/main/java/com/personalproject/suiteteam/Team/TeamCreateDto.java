package com.personalproject.suiteteam.Team;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamCreateDto {
    private Integer projectId;
    private String name;
}
