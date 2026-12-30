package com.projectmanagement.taskservice.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.projectmanagement.taskservice.entity.TaskPriority;
import com.projectmanagement.taskservice.entity.TaskStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TaskResponse {

    private Long id;

    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    private Long projectId;

    private Long assignedToUserId;

    private Long createdBy;

    private LocalDate dueDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}