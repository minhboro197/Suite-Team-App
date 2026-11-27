package com.personalproject.suiteteam.Task;

import com.personalproject.suiteteam.Comment.CommentLastReadService;
import com.personalproject.suiteteam.Project.Project;
import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamMember;
import com.personalproject.suiteteam.Team.TeamMemberRepository;
import com.personalproject.suiteteam.Project.ProjectRepository;
import com.personalproject.suiteteam.Team.TeamRepository;
import com.personalproject.suiteteam.User.UserRepository;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final TaskMapper taskMapper;
    private final CommentLastReadService commentLastReadService;
    // all task from project
//    public List<TaskResponseDto> getAllTaskByProject(Integer projectId){
//
//        return taskMapper.taskToTaskResponseDto(taskRepository.findByProjectId(projectId));
//    }

    // all task from team of project

    public List<TaskResponseDto> getAllTaskByProjectAndTeamId(Integer projectId, Integer teamId, String email){

        List<Task> foundTasks =   taskRepository.findByProjectIdAndTeamId(projectId,teamId);
        List<Integer> taskIds = foundTasks.stream().map(Task::getId).toList();
        Map<Integer,Long> unreadCounts =  commentLastReadService.getUnreadCountsForTasks(email,taskIds);
        return taskMapper.taskToTaskResponseDto(foundTasks, unreadCounts);
    }

    // Get all task for user
    //public List<Task> getTasksForUser(Integer userId){
    //    return taskRepository.findByAssignedToId(userId);
    //}

    public Task createTask(TaskRequestDto task){
        Project project = projectRepository.findById(task.getProject_id())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        //Team team = teamRepository.findById(task.getTeam_id())
          //      .orElseThrow(() -> new RuntimeException("Team not found"));
        //System.out.println(task.getAssigned_to());
        Users member = userRepository.findByEmail(task.getAssigned_to()).orElseThrow(() -> new EntityNotFoundException("No User Found"));
        TeamMember teamMember = teamMemberRepository.findByUserIdAndTeamId(member.getId(), task.getTeam_id())
                .orElseThrow(() -> new RuntimeException("No User found"));

        Task newTask = new Task();
        newTask.setTitle(task.getTitle());
        newTask.setDescription(task.getDescription());
        newTask.setProject(project);
        newTask.setTaskStatus(task.getTaskStatus());
        newTask.setTaskPriority(task.getTaskPriority());

        if(teamMember != null){
            newTask.setAssignedTo(teamMember);
        }
        if (task.getStartTime() == null){
            newTask.setStartTime(LocalDate.now()); // default date of creation
        }else{
            newTask.setStartTime(task.getStartTime());
        }
        if(task.getEndTime() == null){
            newTask.setEndTime(newTask.getStartTime().plusDays(7)); // default 7 days
        }else{
            newTask.setEndTime(task.getEndTime());
        }

        return taskRepository.save(newTask);
    }

    @Transactional
    public List<Task> bulkCreateTasks(List<TaskRequestDto> requests) {
        try {
            System.out.println(requests.toString());
            // 1. Load users and projects in one query each
            Set<String> emails = requests.stream()
                    .map(TaskRequestDto::getAssigned_to)
                    .collect(Collectors.toSet());

            Set<Integer> projectIds = requests.stream()
                    .map(TaskRequestDto::getProject_id)
                    .collect(Collectors.toSet());

            Map<String, Users> usersByEmail = userRepository.findByEmailIn(emails).stream()
                    .collect(Collectors.toMap(Users::getEmail, u -> u));

            Map<Integer, Project> projectById = projectRepository.findByIdIn(projectIds).stream()
                    .collect(Collectors.toMap(Project::getId, p -> p));

            // 2. Load all team members in one query
            Set<Integer> userIds = usersByEmail.values().stream()
                    .map(Users::getId)
                    .collect(Collectors.toSet());

            Set<Integer> teamIds = requests.stream()
                    .map(TaskRequestDto::getTeam_id)
                    .collect(Collectors.toSet());

            Map<String, TeamMember> teamMembers = teamMemberRepository
                    .findByUserIdInAndTeamIdIn(userIds, teamIds).stream()
                    .collect(Collectors.toMap(
                            tm -> tm.getUser().getId() + ":" + tm.getTeam().getId(),
                            tm -> tm));

            // 3. Build tasks from in-memory maps (no DB calls)
            List<Task> tasksToSave = requests.stream().map(req -> {
                System.out.println(req.getAssigned_to());
                Users user = usersByEmail.get(req.getAssigned_to());
                if (user == null) {
                    throw new EntityNotFoundException("No user found: " + req.getAssigned_to());
                }

                TeamMember teamMember = teamMembers.get(user.getId() + ":" + req.getTeam_id());
                if (teamMember == null) {
                    throw new EntityNotFoundException(
                            "User " + req.getAssigned_to() + " not in team " + req.getTeam_id());
                }

                Project project = projectById.get(req.getProject_id());
                if (project == null) {
                    throw new EntityNotFoundException("No project found: " + req.getProject_id());
                }

                Task task = new Task();
                task.setProject(project);
                task.setTitle(req.getTitle().trim());
                task.setDescription(req.getDescription().trim());
                task.setAssignedTo(teamMember);
                task.setTaskPriority(req.getTaskPriority() != null
                        ? req.getTaskPriority() : Task.TaskPriority.MEDIUM);
                task.setStartTime(req.getStartTime());
                task.setEndTime(req.getEndTime());
                // Default if null
                task.setStartTime(req.getStartTime() == null ? LocalDate.now() : req.getStartTime());
                task.setEndTime(req.getEndTime() == null ? task.getStartTime().plusDays(7) : req.getEndTime());

                return task;
            }).toList();
            return taskRepository.saveAll(tasksToSave);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);

        }
    }

    public Task updateTask(TaskRequestDto updatedTask){
        Task existing =  taskRepository.findById(updatedTask.getTaskId()).orElseThrow(
                () -> new EntityNotFoundException("Task not Found"));

        Users member = userRepository.findByEmail(updatedTask.getAssigned_to()).orElseThrow(() -> new EntityNotFoundException("No User Found"));
        TeamMember teamMember = teamMemberRepository.findByUserIdAndTeamId(member.getId(), existing.getAssignedTo().getTeam().getId())
                .orElseThrow(() -> new RuntimeException("No User found"));

        if(teamMember != null){
            existing.setAssignedTo(teamMember);
        }

        existing.setTitle(updatedTask.getTitle());
        existing.setDescription(updatedTask.getDescription());
        existing.setTaskStatus(updatedTask.getTaskStatus());
        existing.setTaskPriority(updatedTask.getTaskPriority());
        existing.setStartTime(updatedTask.getStartTime());
        existing.setEndTime(updatedTask.getEndTime());
        return taskRepository.save(existing);
    }

    public Task statusUpdate(TaskStatusChangeDto taskStatusChangeDto){
        Task existing =  taskRepository.findById(taskStatusChangeDto.getTask_id()).orElseThrow(
                () -> new EntityNotFoundException("Task not Found"));
        existing.setTaskStatus(taskStatusChangeDto.getTask_status());
        return taskRepository.save(existing);
    }

    public void deleteTask(Integer taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new EntityNotFoundException("Task not found");
        }
        taskRepository.deleteById(taskId);
    }

    @Transactional
    public boolean deleteAllTaskForTeam(Integer projectId,Integer teamId){
        int rows = taskRepository.deleteAllByProjectIdAndTeamId(projectId,teamId);
        if (rows > 0){
            return true;
        }
        return false;
    }
}
