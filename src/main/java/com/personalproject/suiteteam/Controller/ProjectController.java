package com.personalproject.suiteteam.Controller;

import com.personalproject.suiteteam.Model.Project;
import com.personalproject.suiteteam.Service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<Project> createProject(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Integer teamId,
            @RequestParam Integer userId
            ){
        return ResponseEntity.ok(projectService.createProject(name,description,teamId,userId));
    }

    // Get projects by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Project>> getProjectsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(projectService.getProjectsByUser(userId));
    }

    // Get projects by member user
    @GetMapping("/userMember/{userId}")
    public ResponseEntity<List<Project>> getProjectsByMemberUser(@PathVariable Integer userId){
        return ResponseEntity.ok(projectService.getProjectsByMemberUser(userId));
    }

    // Update project
    @PutMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(
            @PathVariable Integer projectId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description
    ) {
        return ResponseEntity.ok(projectService.updateProject(projectId, name, description));
    }

    // Delete project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.noContent().build();
    }


}
