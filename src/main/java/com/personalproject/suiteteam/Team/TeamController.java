package com.personalproject.suiteteam.Team;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;
    @PostMapping
    public ResponseEntity<Team> createTeam(@RequestBody TeamCreateDto teamCreateDto, Principal principal){
        return ResponseEntity.ok(teamService.createTeam(teamCreateDto.getProjectId(), teamCreateDto.getName(), principal.getName()));
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<TeamMember> addMemeber(
            @PathVariable Integer teamId,
            @RequestParam Integer userId,
            @RequestParam String role
    ) {
        return ResponseEntity.ok(teamService.addMember(teamId,userId,role));
    }

    @GetMapping("/{teamId}/members")
    public ResponseEntity<List<TeamMemberDto>> getTeamMember(@PathVariable Integer teamId){
        return ResponseEntity.ok(teamService.getMember(teamId));
    }

    @GetMapping("allTeam/project/{projectId}")
    public ResponseEntity<List<TeamListDto>> getAllTeamId(@PathVariable Integer projectId, Principal principal){
        return ResponseEntity.ok(teamService.getAllTeam(projectId,principal.getName()));
    }
}
