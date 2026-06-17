package com.smarttask.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * JPA Entity for Admin User.
 * Admin users have full permissions to manage tasks.
 */
@Entity
@DiscriminatorValue("ADMIN")
@NoArgsConstructor
public class AdminUser extends User {

    public AdminUser(String id, String name) {
        super(id, name);
    }

    @Override
    public boolean canDeleteTasks() {
        return true;
    }

    @Override
    public boolean canUpdate(Task task) {
        return true;
    }
}
