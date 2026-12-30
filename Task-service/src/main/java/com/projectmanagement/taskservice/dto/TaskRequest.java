package com.projectmanagement.taskservice.dto;

import java.time.LocalDate;

import com.projectmanagement.taskservice.entity.TaskPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRequest {

    @NotBlank(message = "Task title is required")
    private String title;

    private String description;

    @NotNull(message = "Project ID is required")
    private Long projectId;

    private Long assignedToUserId;

    private TaskPriority priority;

    private LocalDate dueDate;
}