package com.personalproject.suiteteam.Project;

import com.personalproject.suiteteam.Project.dto.ProjectDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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

    // Bulk update project
    @PutMapping("/bulk-update")
    public ResponseEntity<?> updateProject(@RequestBody ProjectDto request, Principal user){
        try {
            //System.out.println(request.toString());
            projectService.bulkUpdateProject(request, user.getName());
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            // Catches our specific user/email not found errors
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (AccessDeniedException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        catch (Exception e) {
            // General catch-all for other unexpected errors
            //System.out.println(e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during import.");
        }
    }

    // Delete project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk-import")
    public ResponseEntity<?> importProject(@RequestBody ProjectDto request) {
        try {
            //System.out.println(request.toString());
            Project createdProject = projectService.bulkImportProject(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
        } catch (IllegalArgumentException e) {
            // Catches our specific user/email not found errors
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            // General catch-all for other unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during import.");
        }
    }

    @PostMapping("/project-theme")
    public ResponseEntity<?> updateTheme(@RequestParam Integer projectId,
                                         @RequestParam String theme){
        try{
            Project updated = projectService.updateTheme(projectId,theme);
            return ResponseEntity.status(HttpStatus.OK).body(updated);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during edit.");
        }
    }

}
