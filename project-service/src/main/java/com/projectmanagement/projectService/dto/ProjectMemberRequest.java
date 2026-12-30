package com.projectmanagement.projectService.dto;

import com.projectmanagement.projectService.entity.ProjectMemberRole;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectMemberRequest {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotNull(message = "Member role is required")
    private ProjectMemberRole role;
}
