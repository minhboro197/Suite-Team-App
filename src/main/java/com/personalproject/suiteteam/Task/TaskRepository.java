package com.personalproject.suiteteam.Task;

import org.springframework.data.jpa.repository.Modifying;
import com.personalproject.suiteteam.Project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task,Integer> {
    List<Task> findByProjectId(Integer projectId);

    //List<Task> findByAssignedToId(Integer userId);

    @Query(
            value = "SELECT * FROM task WHERE project_id = :projectId AND team_id = :teamId",
            nativeQuery = true
    )
    List<Task> findByProjectIdAndTeamId(
            @Param("projectId") Integer projectId,
            @Param("teamId") Integer teamId
    );

    @Modifying
    @Query( value= "DELETE FROM Task t WHERE t.project_id = :projectId AND t.team_id = :teamId",
            nativeQuery = true)
    int deleteAllByProjectIdAndTeamId(@Param("projectId") Integer projectId, @Param("teamId") Integer teamId);

}
