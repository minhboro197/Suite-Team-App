package com.personalproject.suiteteam.Repository;

import com.personalproject.suiteteam.Model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task,Integer> {
    List<Task> findByProjectId(Integer projectId);
    List<Task> findByAssignedToId(Integer userId);
}
