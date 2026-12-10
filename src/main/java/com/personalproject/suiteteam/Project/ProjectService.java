package com.personalproject.suiteteam.Project;

import com.personalproject.suiteteam.Project.dto.ProjectDto;
import com.personalproject.suiteteam.Project.dto.TeamDto;
import com.personalproject.suiteteam.Project.dto.TeamMemberImportDto;
import com.personalproject.suiteteam.Task.Task;
import com.personalproject.suiteteam.Task.TaskRepository;
import com.personalproject.suiteteam.Task.TaskService;
import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamMember;
import com.personalproject.suiteteam.Team.TeamMemberRepository;
import com.personalproject.suiteteam.User.Users;
import com.personalproject.suiteteam.Team.TeamRepository;
import com.personalproject.suiteteam.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final TaskService taskService;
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
        //System.out.println(email);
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
        project.setTheme(request.getTheme());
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
                        //System.out.println(memberReq.getEmail());
                        Users memberUser = userRepository.findByEmail(memberReq.getEmail())
                                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + memberReq.getEmail()));

                        // Use the constructor you already defined in TeamMember
                        System.out.println(memberReq.getRole());
                        TeamMember teamMember = new TeamMember(savedTeam, memberUser, memberReq.getRole());

                        // Save the TeamMember (Composite key handles mapping)
                        teamMemberRepository.save(teamMember);
                    }
                }
            }
        }
        return savedProject;
    }

    @Transactional
    public void bulkUpdateProject(ProjectDto payload, String creator) {
        Project project = projectRepository.findById(payload.getId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        Users user = project.getCreatedBy();
        if(!user.getEmail().equals(creator)){
            throw new AccessDeniedException("You are not project creator");
        }
        project.setTheme(String.valueOf(payload.getTheme()));
        project.setName(payload.getName());
        project.setDescription(payload.getDescription());


        syncTeams(project, payload.getTeams());

        projectRepository.save(project);
    }

    private void syncTeams(Project project, List<TeamDto> incomingTeams) {
        // Remove teams that are missing from the payload
        List<Integer> incomingTeamIds = incomingTeams.stream()
                .map(TeamDto::getId)
                .filter(Objects::nonNull)
                .toList();


        // Identify exactly which teams are being removed
        List<Team> teamsToRemove = project.getTeams().stream()
                .filter(existingTeam -> !incomingTeamIds.contains(existingTeam.getId()))
                .toList();

        // Unassign tasks BEFORE removing the team
        for (Team team : teamsToRemove) {
            taskService.deleteAllTaskForTeam(project.getId(), team.getId());

            // 4. Now safely remove the team from the project
            team.setProject(null);
            project.getTeams().remove(team);
        }

        // Add new teams (that are in the payload but not in the project)
        for (TeamDto incomingTeam : incomingTeams) {
            if (incomingTeam.getId() == null) {
                //System.out.println("add new team");
                Team newTeam = new Team();
                newTeam.setName(incomingTeam.getName());
                //System.out.println(incomingTeam.getMembers());
                syncMembers(newTeam, incomingTeam.getMembers());
                newTeam.setProject(project);
                project.getTeams().add(newTeam);

            }else{
                Team existingTeam = teamRepository.findById(incomingTeam.getId()).orElseThrow(
                        () -> new IllegalArgumentException("Team not found with id: " + incomingTeam.getId())
                );
                existingTeam.setName(incomingTeam.getName());
                syncMembers(existingTeam,incomingTeam.getMembers());
                teamRepository.save(existingTeam);
            }
        }
    }
//
    private void syncMembers(Team team, List<TeamMemberImportDto> incomingMembers) {
        // A. Remove members missing from payload
        List<String> incomingMemberIds = incomingMembers.stream()
                .map(TeamMemberImportDto::getEmail)
                .filter(Objects::nonNull)
                .toList();

        team.getUsers().removeIf(existingMember -> !incomingMemberIds.contains(existingMember.getUser().getEmail()));

        // B. Update existing and Add new
        for (TeamMemberImportDto dto : incomingMembers) {
            if (dto.getId() != null) {
                // Update Existing
                TeamMember existingMember = team.getUsers().stream()
                        .filter(m -> m.getId().getUserId() == dto.getId())
                        .findFirst().orElseThrow();

                Users memberUser = userRepository.findByEmail(dto.getEmail())
                        .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + dto.getEmail()));

                existingMember.setUser(memberUser);
                existingMember.setRoleInTeam(dto.getRole());
            } else {
                // Add New
                TeamMember newMember = new TeamMember();
                //System.out.println(dto.getEmail());
                Users memberUser = userRepository.findByEmail(dto.getEmail())
                        .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + dto.getEmail()));

                newMember.setUser(memberUser);
                newMember.setRoleInTeam(dto.getRole());
                newMember.setTeam(team); // Set parent relationship

                team.getUsers().add(newMember);
            }
        }
    }


    public Project updateTheme (Integer projectId, String theme) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        project.setTheme(theme);

        return projectRepository.save(project);
    }
}
