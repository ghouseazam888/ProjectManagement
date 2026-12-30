
package com.projectmanagement.projectService.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.projectmanagement.projectService.dto.ProjectPageResponse;
import com.projectmanagement.projectService.dto.ProjectRequest;
import com.projectmanagement.projectService.dto.ProjectResponse;
import com.projectmanagement.projectService.entity.Project;
import com.projectmanagement.projectService.entity.ProjectStatus;
import com.projectmanagement.projectService.exception.ProjectNotFoundException;
import com.projectmanagement.projectService.repository.ProjectRepository;
import com.projectmanagement.projectService.security.ProjectAuthorizationService;
import com.projectmanagement.projectService.service.ProjectService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectAuthorizationService authorizationService;

    @Override
    public ProjectResponse createProject(ProjectRequest request, Long userId) {

        if (projectRepository.existsByNameAndCreatedByAndDeletedFalse(
                request.getName(), userId)) {
            throw new IllegalArgumentException("Project name already exists");
        }

        validateDates(request);

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(ProjectStatus.TO_DO)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .createdBy(userId)
                .build();

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects(Long userId) {

        return projectRepository.findAllAccessibleProjects(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId, Long userId) {

        Project project =
                authorizationService.requireViewAccess(projectId, userId);

        return mapToResponse(project);
    }

    @Override
    public ProjectResponse updateProject(
            Long projectId, ProjectRequest request, Long userId) {

        Project project =
                authorizationService.requireEditAccess(projectId, userId);

        if (projectRepository.existsByNameAndCreatedByAndIdNotAndDeletedFalse(
                request.getName(), project.getCreatedBy(), projectId)) {
            throw new IllegalArgumentException("Project name already exists");
        }

        validateDates(request);

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public void deleteProject(Long projectId, Long userId) {

        Project project =
                authorizationService.requireOwnerAccess(projectId, userId);

        project.setDeleted(true);
        projectRepository.save(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectPageResponse getProjectsWithPagination(
            Long userId, int page, int size,
            String sortBy, String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid page or page size");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Project> projectPage =
                projectRepository.findAccessibleProjects(userId, pageable);

        return mapToPageResponse(projectPage);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectPageResponse searchProjects(
            Long userId, String keyword, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid page or page size");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Project> projectPage =
                projectRepository.searchAccessibleProjects(
                        userId, keyword, pageable);

        return mapToPageResponse(projectPage);
    }

    @Override
    public ProjectResponse updateProjectStatus(
            Long projectId, ProjectStatus status, Long userId) {

        Project project =
                authorizationService.requireEditAccess(projectId, userId);

        project.setStatus(status);

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse restoreProject(Long projectId, Long userId) {

        Project project = projectRepository
                .findByIdAndCreatedByAndDeletedTrue(projectId, userId)
                .orElseThrow(() ->
                        new ProjectNotFoundException("Deleted project not found"));

        if (projectRepository.existsByNameAndCreatedByAndDeletedFalse(
                project.getName(), userId)) {
            throw new IllegalArgumentException(
                    "Another active project already has this name");
        }

        project.setDeleted(false);

        return mapToResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getDeletedProjects(Long userId) {

        return projectRepository.findAllByCreatedByAndDeletedTrue(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Access checks for Task Service
    @Override
    @Transactional(readOnly = true)
    public void checkViewAccess(Long projectId, Long userId) {

        authorizationService.requireViewAccess(projectId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public void checkEditAccess(Long projectId, Long userId) {

        authorizationService.requireEditAccess(projectId, userId);
    }

    private void validateDates(ProjectRequest request) {

        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Project dates are required");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date must be after or equal to start date");
        }
    }

    private ProjectPageResponse mapToPageResponse(Page<Project> projectPage) {

        List<ProjectResponse> projects = projectPage.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ProjectPageResponse.builder()
                .projects(projects)
                .currentPage(projectPage.getNumber())
                .totalPages(projectPage.getTotalPages())
                .totalElements(projectPage.getTotalElements())
                .pageSize(projectPage.getSize())
                .first(projectPage.isFirst())
                .last(projectPage.isLast())
                .build();
    }

    private ProjectResponse mapToResponse(Project project) {

        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus().name())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdBy(project.getCreatedBy())
                .createdAt(project.getCreatedAt())
                .build();
    }
}
