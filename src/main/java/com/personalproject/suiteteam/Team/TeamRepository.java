package com.personalproject.suiteteam.Team;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Integer> {
    Optional<Team> findByName(String name);
    Optional<Team> findById(Integer id);
    @Query("SELECT t FROM Team t WHERE t.id = :teamId AND t.project.id = :projectId")
    Optional<Team> findTeamByItsIdAndProjectId(
            @Param("teamId") Integer teamId,
            @Param("projectId") Integer projectId
    );
    //List<Team> findBy
}
