package com.personalproject.suiteteam.Team;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId>{
    List<TeamMember> findByTeamId(Integer teamId);
    List<TeamMember> findByUserId(Integer userId);
}
