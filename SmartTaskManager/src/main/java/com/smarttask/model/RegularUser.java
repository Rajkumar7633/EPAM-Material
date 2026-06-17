package com.smarttask.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

/**
 * JPA Entity for Regular User.
 * Regular users can only update tasks assigned to them.
 */
@Entity
@DiscriminatorValue("REGULAR")
@NoArgsConstructor
public class RegularUser extends User {

    public RegularUser(String id, String name) {
        super(id, name);
    }

    @Override
    public boolean canDeleteTasks() {
        return false;
    }

    @Override
    public boolean canUpdate(Task task) {
        return task.isAssignedTo(this.getId());
    }
}
