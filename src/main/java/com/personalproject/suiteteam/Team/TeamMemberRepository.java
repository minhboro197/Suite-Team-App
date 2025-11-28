package com.personalproject.suiteteam.Team;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId>{
    List<TeamMember> findByTeamId(Integer teamId);
    List<TeamMember> findByUserId(Integer userId);
    Optional<TeamMember> findByUserIdAndTeamId(Integer userId, Integer teamId);
}
