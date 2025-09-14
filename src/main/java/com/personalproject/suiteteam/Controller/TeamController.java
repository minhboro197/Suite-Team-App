package com.personalproject.suiteteam.Controller;

import com.personalproject.suiteteam.Model.Team;
import com.personalproject.suiteteam.Model.TeamMember;
import com.personalproject.suiteteam.Service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;
    @PostMapping
    public ResponseEntity<Team> createTeam(@RequestParam String name){
        return ResponseEntity.ok(teamService.createTeam(name));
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
    public ResponseEntity<List<TeamMember>> getTeamMember(@PathVariable Integer teamId){
        return ResponseEntity.ok(teamService.getMember(teamId));
    }
}
