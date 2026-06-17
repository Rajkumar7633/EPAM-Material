package com.smarttask.dto;

import com.smarttask.model.Priority;
import com.smarttask.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for creating a new task.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {

    @NotBlank(message = "Title cannot be blank")
    private String title;

    @NotNull(message = "Priority is required")
    private Priority priority;
}
