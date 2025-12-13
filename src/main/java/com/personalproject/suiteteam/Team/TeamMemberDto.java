package com.personalproject.suiteteam.Team;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberDto {
    private Integer teamId;
    private Integer userId;
    private String email;
    private String roleInTeam;
}
