package com.personalproject.suiteteam.Team;

import com.personalproject.suiteteam.User.UserService;
import com.personalproject.suiteteam.User.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Mapper {
    private final TeamRepository teamRepository;
    private final UserService userService;
    public List<TeamListDto> mapToTeamListDto(List<TeamMember> teamMembers) {
        return teamMembers.stream()
                .map(teamMember -> {
                    Integer teamId = teamMember.getId().getTeamId();
                    Team team = teamRepository.findById(teamId).orElseThrow(() -> new RuntimeException("Team not found: " + teamId));
                    return new TeamListDto(team.getId(), team.getName());
                }).toList();
    }

    public List<TeamMemberDto> mapToTeamMemberDto(List<TeamMember> teamMemberList){
        return teamMemberList.stream()
                .map(teamMember -> {
                    Integer userId = teamMember.getId().getUserId();
                    Users user = userService.getUserById(userId);
                     TeamMemberDto teamMemberDto = new TeamMemberDto();
                     teamMemberDto.setTeamId(teamMember.getId().getTeamId());
                     teamMemberDto.setEmail(user.getEmail());
                     teamMemberDto.setUserId(userId);
                     teamMemberDto.setRoleInTeam(teamMember.getRoleInTeam());
                     return teamMemberDto;
                }).toList();
    }
}
