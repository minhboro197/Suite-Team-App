package com.personalproject.suiteteam.Team;

import com.personalproject.suiteteam.Project.Project;
import com.personalproject.suiteteam.Project.ProjectRepository;
import com.personalproject.suiteteam.User.Users;
import com.personalproject.suiteteam.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final ProjectRepository projectRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final Mapper mapper;
    // create team
    public Team createTeam(Integer projectId,String name, String email){
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("No user found"));
        Project project = projectRepository.findById(projectId).orElseThrow(()-> new RuntimeException("No project found"));
        Team team = new Team();
        team.setName(name);
        team.setProject(project);
        Team savedTeam = teamRepository.save(team);
        addMember(savedTeam.getId(), user.getId(), "Manager"); // Add team creator as Manager
        return savedTeam;
    }


    // addd member
    public TeamMember addMember (Integer teamId, Integer userId, String role){
        Team team = teamRepository.findById(teamId).orElseThrow(()-> new RuntimeException("Team not found"));
        Users user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        TeamMemberId teamMemberId = new TeamMemberId(teamId, userId);
        if(teamMemberRepository.existsById(teamMemberId)){
            throw new RuntimeException("User already in team");
        }

        TeamMember member = new TeamMember();
        member.setId(teamMemberId);
        member.setTeam(team);
        member.setUser(user);
        member.setRoleInTeam(role);
        return teamMemberRepository.save(member);
    }
    //get team members
    public List<TeamMemberDto> getMember(Integer teamId){

        return mapper.mapToTeamMemberDto(teamMemberRepository.findByTeamId(teamId));
    }

    public List<TeamListDto> getAllTeam(Integer projectId,String email){
        Users user =  userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        return mapper.mapToTeamListDto(teamMemberRepository.findByUserId(user.getId()),projectId);
    }

    public Team getTeamById(Integer teamId){
        return teamRepository.findById(teamId).orElseThrow(() -> new RuntimeException("Team not found"));
    }

    public Team updateTheme(Integer teamId, String theme) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        team.setTheme(theme);
        return teamRepository.save(team);
    }
}
