package com.smarttask.service;

import com.smarttask.exception.TaskNotFoundException;
import com.smarttask.model.Priority;
import com.smarttask.model.Task;
import com.smarttask.model.TaskStatus;
import com.smarttask.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing tasks.
 * Provides CRUD operations and filtering capabilities for tasks.
 */
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    /**
     * Create a new task.
     */
    public Task createTask(String title, Priority priority) {
        Task task = new Task(UUID.randomUUID().toString(), title, priority, TaskStatus.NEW, null);
        return taskRepository.save(task);
    }

    /**
     * Get task by ID or throw exception if not found.
     */
    public Task getTaskById(String taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));
    }

    /**
     * Find task by ID (Optional).
     */
    public Optional<Task> findTaskById(String taskId) {
        return taskRepository.findById(taskId);
    }

    /**
     * Get all tasks.
     */
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    /**
     * Update a task.
     */
    public Task updateTask(String taskId, String title, Priority priority, TaskStatus status, String assignedUserId) {
        Task task = getTaskById(taskId);
        
        if (title != null && !title.isBlank()) {
            task.setTitle(title);
        }
        if (priority != null) {
            task.setPriority(priority);
        }
        if (status != null) {
            task.setStatus(status);
        }
        if (assignedUserId != null) {
            // Verify user exists
            userService.getUserById(assignedUserId);
            task.setAssignedUserId(assignedUserId);
        }
        
        return taskRepository.save(task);
    }

    /**
     * Delete a task.
     */
    public void deleteTask(String taskId) {
        Task task = getTaskById(taskId);
        taskRepository.delete(task);
    }

    /**
     * Get tasks by user ID.
     */
    public List<Task> getTasksByUserId(String userId) {
        return taskRepository.findByAssignedUserId(userId);
    }

    /**
     * Get tasks by priority.
     */
    public List<Task> getTasksByPriority(Priority priority) {
        return taskRepository.findByPriority(priority);
    }

    /**
     * Get tasks by status.
     */
    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    /**
     * Assign task to a user.
     */
    public Task assignTask(String taskId, String userId) {
        Task task = getTaskById(taskId);
        userService.getUserById(userId); // Verify user exists
        task.setAssignedUserId(userId);
        return taskRepository.save(task);
    }

    /**
     * Unassign task from user.
     */
    public Task unassignTask(String taskId) {
        Task task = getTaskById(taskId);
        task.setAssignedUserId(null);
        return taskRepository.save(task);
    }

    /**
     * Get task summary report.
     */
    public Map<String, Object> getTaskSummary() {
        List<Task> allTasks = getAllTasks();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalTasks", allTasks.size());
        
        // Count by status
        Map<TaskStatus, Long> byStatus = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
        summary.put("byStatus", byStatus);
        
        // Count by priority
        Map<Priority, Long> byPriority = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));
        summary.put("byPriority", byPriority);
        
        // Count assigned vs unassigned
        long assignedCount = allTasks.stream()
                .filter(t -> t.getAssignedUserId() != null)
                .count();
        summary.put("assigned", assignedCount);
        summary.put("unassigned", allTasks.size() - assignedCount);
        
        return summary;
    }
}
