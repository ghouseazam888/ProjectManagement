package com.projectmanagement.taskservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProjectAccessResponse {

    private Long projectId;

    private Long userId;

    private String permission;

    private boolean allowed;
}