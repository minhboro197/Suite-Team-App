package com.personalproject.suiteteam.Repository;

import com.personalproject.suiteteam.Model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
    List<Project> findByTeamId(Integer teamId);
    List<Project> findByCreatedById(Integer userId);
    @Query("SELECT p FROM Project p JOIN p.team t JOIN t.users m WHERE m.user.id = :userId")
    List<Project> findProjectsForUser(@Param("userId") Integer userId);


}
