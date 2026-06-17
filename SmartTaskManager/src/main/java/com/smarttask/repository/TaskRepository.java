package com.smarttask.repository;

import com.smarttask.model.Task;
import com.smarttask.model.Priority;
import com.smarttask.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Task entity.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    /**
     * Find all tasks by assigned user ID.
     */
    List<Task> findByAssignedUserId(String assignedUserId);

    /**
     * Find all tasks by priority.
     */
    List<Task> findByPriority(Priority priority);

    /**
     * Find all tasks by status.
     */
    List<Task> findByStatus(TaskStatus status);
}
