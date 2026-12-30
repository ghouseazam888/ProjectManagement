
package com.projectmanagement.projectService.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.projectmanagement.projectService.dto.ProjectPageResponse;
import com.projectmanagement.projectService.dto.ProjectRequest;
import com.projectmanagement.projectService.dto.ProjectResponse;
import com.projectmanagement.projectService.dto.ProjectStatusRequest;
import com.projectmanagement.projectService.security.AuthenticationUtil;
import com.projectmanagement.projectService.service.ProjectService;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final AuthenticationUtil authenticationUtil;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request) {

        Long userId = authenticationUtil.getCurrentUserId();

        ProjectResponse response =
                projectService.createProject(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.getAllProjects(userId));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.getProjectById(projectId, userId));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequest request) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.updateProject(projectId, request, userId));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId) {

        Long userId = authenticationUtil.getCurrentUserId();

        projectService.deleteProject(projectId, userId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/page")
    public ResponseEntity<ProjectPageResponse> getProjectsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.getProjectsWithPagination(
                        userId, page, size, sortBy, direction));
    }

    @GetMapping("/search")
    public ResponseEntity<ProjectPageResponse> searchProjects(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.searchProjects(userId, keyword, page, size));
    }

    @PatchMapping("/{projectId}/status")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectStatusRequest request) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.updateProjectStatus(
                        projectId, request.getStatus(), userId));
    }

    @PatchMapping("/{projectId}/restore")
    public ResponseEntity<ProjectResponse> restoreProject(
            @PathVariable Long projectId) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.restoreProject(projectId, userId));
    }

    @GetMapping("/deleted")
    public ResponseEntity<List<ProjectResponse>> getDeletedProjects() {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                projectService.getDeletedProjects(userId));
    }

    // Access endpoint used by Task Service
    @GetMapping("/{projectId}/access/{permission}")
    public ResponseEntity<Void> checkProjectAccess(
            @PathVariable Long projectId,
            @PathVariable String permission) {

        Long userId = authenticationUtil.getCurrentUserId();

        if ("view".equalsIgnoreCase(permission)) {

            projectService.checkViewAccess(projectId, userId);

        } else if ("edit".equalsIgnoreCase(permission)) {

            projectService.checkEditAccess(projectId, userId);

        } else {

            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }
}
