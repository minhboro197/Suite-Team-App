package com.personalproject.suiteteam.Repository;

import com.personalproject.suiteteam.Model.TeamMember;
import com.personalproject.suiteteam.Model.TeamMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId>{
    List<TeamMember> findByTeamId(Integer teamId);
    List<TeamMember> findByUserId(Integer userId);
}
