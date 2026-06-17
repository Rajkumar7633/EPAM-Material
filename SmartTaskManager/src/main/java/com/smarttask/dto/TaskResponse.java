package com.smarttask.dto;

import com.smarttask.model.Priority;
import com.smarttask.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Task response in API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private String id;
    private String title;
    private Priority priority;
    private TaskStatus status;
    private String assignedUserId;
}
