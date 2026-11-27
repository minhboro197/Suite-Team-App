package com.personalproject.suiteteam.Task;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.personalproject.suiteteam.Comment.Comment;
import com.personalproject.suiteteam.Project.Project;
import com.personalproject.suiteteam.Team.TeamMember;
import com.personalproject.suiteteam.User.Users;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "task")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumns({
            @JoinColumn(name = "team_id", referencedColumnName = "team_id"),
            @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    })
    private TeamMember assignedTo;

    private String title;
    private String description;
    public enum TaskStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    public enum TaskPriority {
        LOW,
        MEDIUM,
        HIGH
    }
    @Enumerated(EnumType.STRING)
    @Column(name = "task_status")
    private TaskStatus taskStatus = TaskStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_priority")
    private TaskPriority taskPriority = TaskPriority.MEDIUM;

    private LocalDate startTime;

    private LocalDate endTime;

//    @OneToMany(mappedBy = "task", cascade = CascadeType.REMOVE, orphanRemoval = true)
//    private List<Comment> comments = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "create_at",nullable = false,updatable = false)
    private LocalDateTime createAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

