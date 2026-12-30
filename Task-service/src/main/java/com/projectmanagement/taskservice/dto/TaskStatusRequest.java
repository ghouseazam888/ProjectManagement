package com.projectmanagement.taskservice.dto;

import com.projectmanagement.taskservice.entity.TaskStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskStatusRequest {

    @NotNull(message = "Task status is required")
    private TaskStatus status;
}