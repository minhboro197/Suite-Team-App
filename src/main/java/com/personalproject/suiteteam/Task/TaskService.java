package com.personalproject.suiteteam.Task;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final TaskMapper taskMapper;
    // all task from project
    public List<TaskResponseDto> getAllTaskByProject(Integer projectId){

        return taskMapper.taskToTaskResponseDto(taskRepository.findByProjectId(projectId));
    }

    // all task from team of project

    public List<TaskResponseDto> getAllTaskByProjectAndTeamId(Integer projectId, Integer teamId){
        return taskMapper.taskToTaskResponseDto(taskRepository.findByProjectIdAndTeamId(projectId,teamId));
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
