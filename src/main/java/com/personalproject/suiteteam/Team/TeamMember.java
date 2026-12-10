package com.personalproject.suiteteam.Team;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.personalproject.suiteteam.Task.Task;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.*;

import javax.annotation.Nullable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "team_member")
public class TeamMember {
    @EmbeddedId
    private TeamMemberId id = new TeamMemberId();

    private String roleInTeam;

    public String getRoleInTeam() {
        return roleInTeam;
    }

    public void setRoleInTeam(String roleInTeam) {
        this.roleInTeam = roleInTeam;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("teamId")
    @JsonIgnore
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JsonIgnore  // dont join in return
    private Users user;


    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    // ===== Lifecycle hook to auto-set joinedAt =====
    @PrePersist
    protected void onCreate() {
        this.joinedAt = LocalDateTime.now();
    }

    public TeamMember() {

    }

    public TeamMember(Team team, Users member, String roleInTeam) {
        this.roleInTeam = roleInTeam;
        this.team = team;
        this.user = member;
        this.id = new TeamMemberId(team.getId(), member.getId());
        this.joinedAt = LocalDateTime.now();
    }

    public TeamMemberId getId() {
        return id;
    }

    public void setId(TeamMemberId id) {
        this.id = id;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

}
