package com.personalproject.suiteteam.Team;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId>{
    List<TeamMember> findByTeamId(Integer teamId);
    List<TeamMember> findByUserId(Integer userId);
    Optional<TeamMember> findByUserIdAndTeamId(Integer userId, Integer teamId);

    List<TeamMember> findByUserIdInAndTeamIdIn(Set<Integer> userIds, Set<Integer> teamIds);
}
