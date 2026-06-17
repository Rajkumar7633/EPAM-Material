package com.smarttask.controller;

import com.smarttask.dto.ApiResponse;
import com.smarttask.dto.CreateTaskRequest;
import com.smarttask.dto.TaskResponse;
import com.smarttask.dto.UpdateTaskRequest;
import com.smarttask.model.Priority;
import com.smarttask.model.Task;
import com.smarttask.model.TaskStatus;
import com.smarttask.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Task Management API.
 * Provides endpoints for CRUD operations and task filtering.
 * 
 * Base URL: /api/tasks
 */
@Slf4j
@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /**
     * Create a new task.
     * POST /api/tasks
     * 
     * @param request CreateTaskRequest with title and priority
     * @return Created task
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        log.info("Creating new task: title={}, priority={}", request.getTitle(), request.getPriority());
        Task task = taskService.createTask(request.getTitle(), request.getPriority());
        TaskResponse response = mapToResponse(task);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Task created successfully", response));
    }

    /**
     * Get task by ID.
     * GET /api/tasks/{taskId}
     * 
     * @param taskId Task ID
     * @return Task details
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(@PathVariable String taskId) {
        log.info("Fetching task with id: {}", taskId);
        Task task = taskService.getTaskById(taskId);
        TaskResponse response = mapToResponse(task);
        return ResponseEntity.ok(new ApiResponse<>(true, "Task retrieved successfully", response));
    }

    /**
     * Get all tasks.
     * GET /api/tasks
     * 
     * @return List of all tasks
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAllTasks() {
        log.info("Fetching all tasks");
        List<Task> tasks = taskService.getAllTasks();
        List<TaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tasks retrieved successfully", responses));
    }

    /**
     * Update a task.
     * PUT /api/tasks/{taskId}
     * 
     * @param taskId Task ID
     * @param request UpdateTaskRequest with fields to update
     * @return Updated task
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskRequest request) {
        log.info("Updating task: id={}", taskId);
        Task task = taskService.updateTask(taskId, request.getTitle(), request.getPriority(),
                request.getStatus(), request.getAssignedUserId());
        TaskResponse response = mapToResponse(task);
        return ResponseEntity.ok(new ApiResponse<>(true, "Task updated successfully", response));
    }

    /**
     * Delete a task.
     * DELETE /api/tasks/{taskId}
     * 
     * @param taskId Task ID
     * @return Success message
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Object>> deleteTask(@PathVariable String taskId) {
        log.info("Deleting task: id={}", taskId);
        taskService.deleteTask(taskId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Task deleted successfully", null));
    }

    /**
     * Get tasks by user ID.
     * GET /api/tasks/user/{userId}
     * 
     * @param userId User ID
     * @return List of tasks assigned to user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByUserId(@PathVariable String userId) {
        log.info("Fetching tasks for user: {}", userId);
        List<Task> tasks = taskService.getTasksByUserId(userId);
        List<TaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tasks retrieved successfully", responses));
    }

    /**
     * Get tasks by priority.
     * GET /api/tasks/priority/{priority}
     * 
     * @param priority Priority level (HIGH, MEDIUM, LOW)
     * @return List of tasks with specified priority
     */
    @GetMapping("/priority/{priority}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByPriority(
            @PathVariable Priority priority) {
        log.info("Fetching tasks by priority: {}", priority);
        List<Task> tasks = taskService.getTasksByPriority(priority);
        List<TaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tasks retrieved successfully", responses));
    }

    /**
     * Get tasks by status.
     * GET /api/tasks/status/{status}
     * 
     * @param status Task status (NEW, IN_PROGRESS, COMPLETED, CANCELLED)
     * @return List of tasks with specified status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByStatus(
            @PathVariable TaskStatus status) {
        log.info("Fetching tasks by status: {}", status);
        List<Task> tasks = taskService.getTasksByStatus(status);
        List<TaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tasks retrieved successfully", responses));
    }

    /**
     * Assign task to a user.
     * POST /api/tasks/{taskId}/assign/{userId}
     * 
     * @param taskId Task ID
     * @param userId User ID
     * @return Updated task
     */
    @PostMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @PathVariable String taskId,
            @PathVariable String userId) {
        log.info("Assigning task {} to user {}", taskId, userId);
        Task task = taskService.assignTask(taskId, userId);
        TaskResponse response = mapToResponse(task);
        return ResponseEntity.ok(new ApiResponse<>(true, "Task assigned successfully", response));
    }

    /**
     * Unassign task from user.
     * POST /api/tasks/{taskId}/unassign
     * 
     * @param taskId Task ID
     * @return Updated task
     */
    @PostMapping("/{taskId}/unassign")
    public ResponseEntity<ApiResponse<TaskResponse>> unassignTask(@PathVariable String taskId) {
        log.info("Unassigning task: {}", taskId);
        Task task = taskService.unassignTask(taskId);
        TaskResponse response = mapToResponse(task);
        return ResponseEntity.ok(new ApiResponse<>(true, "Task unassigned successfully", response));
    }

    /**
     * Get task summary report.
     * GET /api/tasks/summary/report
     * 
     * @return Summary statistics
     */
    @GetMapping("/summary/report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTaskSummary() {
        log.info("Generating task summary report");
        Map<String, Object> summary = taskService.getTaskSummary();
        return ResponseEntity.ok(new ApiResponse<>(true, "Summary report generated", summary));
    }

    /**
     * Convert Task entity to TaskResponse DTO.
     */
    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getPriority(),
                task.getStatus(),
                task.getAssignedUserId()
        );
    }
}
