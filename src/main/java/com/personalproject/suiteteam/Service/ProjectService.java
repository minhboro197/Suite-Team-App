package com.personalproject.suiteteam.Service;

import com.personalproject.suiteteam.Model.Project;
import com.personalproject.suiteteam.Model.Team;
import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Repository.ProjectRepository;
import com.personalproject.suiteteam.Repository.TeamRepository;
import com.personalproject.suiteteam.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    // Create project
    public Project createProject(String name, String description,Integer teamId, Integer userId){
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setTeam(team);
        project.setCreatedBy(user);

        return projectRepository.save(project);
    }


    // update project
    public Project updateProject(Integer projectId, String name, String description) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        project.setName(name);
        project.setDescription(description);

        return projectRepository.save(project);
    }

    // Delete project
    public void deleteProject(Integer projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new RuntimeException("Project not found");
        }
        projectRepository.deleteById(projectId);
    }

    // Get all projects for a team
    public List<Project> getProjectsByTeam(Integer teamId) {
        return projectRepository.findByTeamId(teamId);
    }

    // Get all projects by created user
    public List<Project> getProjectsByUser(Integer userId) {
        return projectRepository.findByCreatedById(userId);
    }

    // Get all projects by member user
    public List<Project> getProjectsByMemberUser(Integer userId){
        return projectRepository.findProjectsForUser(userId);
    }

}
