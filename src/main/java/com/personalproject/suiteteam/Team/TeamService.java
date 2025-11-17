package com.personalproject.suiteteam.Team;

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
    private final TeamMemberRepository teamMemberRepository;

    // create team
    public Team createTeam(String name){
        Team team = new Team();
        team.setName(name);
        return teamRepository.save(team);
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
    public List<TeamMember> getMember(Integer teamId){
        return teamMemberRepository.findByTeamId(teamId);
    }
}
