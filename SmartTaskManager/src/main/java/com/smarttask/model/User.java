package com.smarttask.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Abstract JPA Entity for User.
 * Base class for different user types (Admin, Regular).
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
@Data
@NoArgsConstructor
public abstract class User {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    protected User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Check if user can delete tasks.
     */
    public abstract boolean canDeleteTasks();

    /**
     * Check if user can update a task.
     */
    public abstract boolean canUpdate(Task task);
}
