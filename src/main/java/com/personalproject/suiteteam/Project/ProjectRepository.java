package com.personalproject.suiteteam.Project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
    //List<Project> findByTeamId(Integer teamId);
    List<Project> findByCreatedById(Integer userId);

    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN p.teams t " +
            "JOIN t.users m " +
            "WHERE m.id.userId = :userId")
    List<Project> findProjectsForUser(@Param("userId") Integer userId);


    List<Project> findByIdIn(Set<Integer> projectIds);
}
