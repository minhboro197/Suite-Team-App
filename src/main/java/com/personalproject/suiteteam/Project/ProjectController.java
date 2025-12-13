package com.personalproject.suiteteam.Project;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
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
            Principal principal
            ){
        return ResponseEntity.ok(projectService.createProject(name,description,principal.getName()));
    }

    // Get projects by user
    @GetMapping("/user")
    public ResponseEntity<List<Project>> getProjectsByUser(Principal principal) {
        return ResponseEntity.ok(projectService.getProjectsByUser(principal.getName()));
    }

    // Get projects by member user
    @GetMapping("/userMember")
    public ResponseEntity<List<Project>> getProjectsByMemberUser(Principal principal){
        return ResponseEntity.ok(projectService.getProjectsByMemberUser(principal.getName()));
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
