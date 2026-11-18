package com.personalproject.suiteteam.Team;

import com.personalproject.suiteteam.User.UserService;
import com.personalproject.suiteteam.User.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class Mapper {
    private final TeamRepository teamRepository;
    private final UserService userService;
    public List<TeamListDto> mapToTeamListDto(List<TeamMember> teamMembers, Integer projectId) {
        return teamMembers.stream()
                .map(teamMember -> {
                    Integer teamId = teamMember.getId().getTeamId();
                    return teamRepository.findTeamByItsIdAndProjectId(teamId, projectId);
                })
                .flatMap(Optional::stream)
                .map(team -> new TeamListDto(team.getId(), team.getName(), team.getTheme()))
                .toList();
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
