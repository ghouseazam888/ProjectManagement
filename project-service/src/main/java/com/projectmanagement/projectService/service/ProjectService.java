
package com.projectmanagement.projectService.service;

import java.util.List;

import com.projectmanagement.projectService.dto.ProjectPageResponse;
import com.projectmanagement.projectService.dto.ProjectRequest;
import com.projectmanagement.projectService.dto.ProjectResponse;
import com.projectmanagement.projectService.entity.ProjectStatus;

public interface ProjectService {

    ProjectResponse createProject(ProjectRequest request, Long userId);

    List<ProjectResponse> getAllProjects(Long userId);

    ProjectResponse getProjectById(Long projectId, Long userId);

    ProjectResponse updateProject(
            Long projectId, ProjectRequest request, Long userId);

    void deleteProject(Long projectId, Long userId);

    ProjectPageResponse getProjectsWithPagination(
            Long userId, int page, int size, String sortBy, String direction);

    ProjectPageResponse searchProjects(
            Long userId, String keyword, int page, int size);

    ProjectResponse updateProjectStatus(
            Long projectId, ProjectStatus status, Long userId);

    ProjectResponse restoreProject(Long projectId, Long userId);

    List<ProjectResponse> getDeletedProjects(Long userId);

    // Access checks for Task Service
    void checkViewAccess(Long projectId, Long userId);

    void checkEditAccess(Long projectId, Long userId);
}
