package com.personalproject.suiteteam.Team;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamListDto {
    private Integer teamId;
    private String teamName;
    private String theme;
}
