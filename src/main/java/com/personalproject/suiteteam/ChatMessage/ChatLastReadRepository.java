package com.personalproject.suiteteam.ChatMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatLastReadRepository extends JpaRepository<ChatLastRead, Integer> {
    Optional<ChatLastRead> findByUserIdAndTeamId(Integer userId, Integer teamId);
}
