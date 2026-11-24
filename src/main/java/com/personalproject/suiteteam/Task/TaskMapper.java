package com.personalproject.suiteteam.Task;

import com.personalproject.suiteteam.Team.Team;
import com.personalproject.suiteteam.Team.TeamService;
import com.personalproject.suiteteam.User.UserService;
import com.personalproject.suiteteam.User.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TaskMapper {
    private final UserService userService;
    private final TeamService teamService;

    public List<TaskResponseDto> taskToTaskResponseDto(List<Task> taskList, Map<Integer,Long> unreadCounts){
        return taskList.stream()
                .map(task -> {
                    Integer userId = task.getAssignedTo().getId().getUserId();
                    Integer teamId = task.getAssignedTo().getId().getTeamId();
                    //System.out.println(teamId);
                    Users user = userService.getUserById(userId);
                    Team team = teamService.getTeamById(teamId);

                    TaskResponseDto taskResponseDto = new TaskResponseDto();
                    taskResponseDto.setId(task.getId());
                    taskResponseDto.setProject_id(task.getProject().getId());
                    taskResponseDto.setProjectName(task.getProject().getName());
                    taskResponseDto.setTeamId(teamId);
                    taskResponseDto.setTeamName(team.getName());
                    taskResponseDto.setAssignedToId(userId);
                    taskResponseDto.setAssignedToEmail(user.getEmail());
                    taskResponseDto.setAssignedToRole(task.getAssignedTo().getRoleInTeam());
                    taskResponseDto.setTitle(task.getTitle());
                    taskResponseDto.setDescription(task.getDescription());
                    taskResponseDto.setTaskStatus(task.getTaskStatus());
                    taskResponseDto.setTaskPriority(task.getTaskPriority());
                    taskResponseDto.setStartTime(task.getStartTime());
                    taskResponseDto.setEndTime(task.getEndTime());
                    taskResponseDto.setUnreadCount(unreadCounts.get(task.getId()));
                    return taskResponseDto;
                }).toList();
    }
}
