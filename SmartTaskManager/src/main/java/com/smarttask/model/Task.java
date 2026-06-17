package com.smarttask.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA Entity for Task.
 * Represents a task in the system with title, priority, and status.
 */
@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.NEW;

    @Column(name = "assigned_user_id")
    private String assignedUserId;

    /**
     * Check if task is assigned to a specific user.
     */
    public boolean isAssignedTo(String userId) {
        return assignedUserId != null && assignedUserId.equals(userId);
    }
}
