package com.personalproject.suiteteam.Project;

import com.personalproject.suiteteam.Project.dto.ProjectDto;
import com.personalproject.suiteteam.Project.dto.TeamDto;
import com.personalproject.suiteteam.Project.dto.TeamMemberImportDto;
import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamMember;
import com.personalproject.suiteteam.Team.TeamMemberRepository;
import com.personalproject.suiteteam.User.Users;
import com.personalproject.suiteteam.Team.TeamRepository;
import com.personalproject.suiteteam.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    // Create project
    public Project createProject(String name, String description, String email){
        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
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
//    public List<Project> getProjectsByTeam(Integer teamId) {
//        return projectRepository.findByTeamId(teamId);
//    }

    // Get all projects by created user
    public List<Project> getProjectsByUser(String email) {
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("No User found"));
        return projectRepository.findByCreatedById(user.getId());
    }

    // Get all projects by member user
    public List<Project> getProjectsByMemberUser(String email){
        System.out.println(email);
        Users user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("User Not Found"));
        //teamMemberRepository.findByUserId(user.getId());
        return projectRepository.findProjectsForUser(user.getId());
        //return null;
    }

    @Transactional
    public Project bulkImportProject(ProjectDto request){
        Users creator = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Creator user not found with email: " + request.getEmail()));

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setCreatedBy(creator);

        Project savedProject = projectRepository.save(project);
        if (request.getTeams() != null) {
            for (TeamDto teamReq : request.getTeams()) {
                Team team = new Team();
                team.setName(teamReq.getName());
                team.setProject(savedProject); // Link to the saved project

                // Save to generate the Team ID
                Team savedTeam = teamRepository.save(team);

                // 4. Process Team Members if they exist
                if (teamReq.getMembers() != null) {
                    for (TeamMemberImportDto memberReq : teamReq.getMembers()) {
                        // Lookup the user by email
                        System.out.println(memberReq.getEmail());
                        Users memberUser = userRepository.findByEmail(memberReq.getEmail())
                                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + memberReq.getEmail()));

                        // Use the constructor you already defined in TeamMember
                        TeamMember teamMember = new TeamMember(savedTeam, memberUser, memberReq.getRole());

                        // Save the TeamMember (Composite key handles mapping)
                        teamMemberRepository.save(teamMember);
                    }
                }
            }
        }
        return savedProject;
    }

}
