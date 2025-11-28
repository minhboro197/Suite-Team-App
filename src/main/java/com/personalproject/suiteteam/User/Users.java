package com.personalproject.suiteteam.User;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.personalproject.suiteteam.Team.TeamMember;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "age", nullable = true)
    private int age;

    @Column(nullable = false)
    private String email;

    @Column(name = "name")
    private String name;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Column(nullable = false)
    private String roles;

    @CreationTimestamp
    @Column(name = "create_at",nullable = true,updatable = false)
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamMember> teams = new HashSet<>();

    public Set<TeamMember> getTeams() {
        return teams;
    }

    public void setTeams(Set<TeamMember> teams) {
        this.teams = teams;
    }

}
