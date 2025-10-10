package com.personalproject.suiteteam.Service;

import com.personalproject.suiteteam.Dto.TaskRequestDto;
import com.personalproject.suiteteam.Dto.TaskStatusChangeDto;
import com.personalproject.suiteteam.Model.Project;
import com.personalproject.suiteteam.Model.Task;
import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Repository.ProjectRepository;
import com.personalproject.suiteteam.Repository.TaskRepository;
import com.personalproject.suiteteam.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    // all task from project
    public List<Task> getAllTaskByProject(Integer projectId){
        return taskRepository.findByProjectId(projectId);
    }

    // Get all task for user
    public List<Task> getTasksForUser(Integer userId){
        return taskRepository.findByAssignedToId(userId);
    }

    public Task createTask(TaskRequestDto task){
        Project project = projectRepository.findById(task.getProject_id())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        Users user = userRepository.findById(task.getAssigned_to())
                .orElseThrow(() -> new RuntimeException("No User found"));
        Task newTask = new Task();
        newTask.setTitle("My Task");
        newTask.setProject(project);
        if(user != null){
            newTask.setAssignedTo(user);
        }
        return taskRepository.save(newTask);
    }

    public Task updateTask( Integer taskId,TaskRequestDto updatetedTask){
        Task existing =  taskRepository.findById(taskId).orElseThrow(
                () -> new EntityNotFoundException("Task not Found"));
        existing.setTitle(updatetedTask.getTitle());
        existing.setDescription(updatetedTask.getDescription());
        existing.setTaskStatus(updatetedTask.getTaskStatus());
        existing.setTaskPriority(updatetedTask.getTaskPriority());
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
}
