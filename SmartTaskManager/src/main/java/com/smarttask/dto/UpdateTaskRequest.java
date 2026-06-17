package com.smarttask.dto;

import com.smarttask.model.Priority;
import com.smarttask.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating an existing task.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {

    private String title;

    private Priority priority;

    private TaskStatus status;

    private String assignedUserId;
}
