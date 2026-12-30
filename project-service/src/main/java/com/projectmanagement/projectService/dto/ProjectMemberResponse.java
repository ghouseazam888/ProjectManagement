package com.projectmanagement.projectService.dto;

import java.time.LocalDateTime;

import com.projectmanagement.projectService.entity.ProjectMemberRole;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberResponse {

    private Long id;
    private Long projectId;
    private Long userId;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;
}