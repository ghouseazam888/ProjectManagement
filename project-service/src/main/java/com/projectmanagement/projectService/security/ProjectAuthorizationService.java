
package com.projectmanagement.projectService.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import com.projectmanagement.projectService.entity.Project;
import com.projectmanagement.projectService.entity.ProjectMember;
import com.projectmanagement.projectService.entity.ProjectMemberRole;
import com.projectmanagement.projectService.exception.ProjectAccessDeniedException;
import com.projectmanagement.projectService.exception.ProjectNotFoundException;
import com.projectmanagement.projectService.repository.ProjectMemberRepository;
import com.projectmanagement.projectService.repository.ProjectRepository;

@Service
@RequiredArgsConstructor
public class ProjectAuthorizationService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;

    private static final Logger log =
            LoggerFactory.getLogger(ProjectAuthorizationService.class);

    // CHECK VIEW PERMISSION
    public Project requireViewAccess(Long projectId, Long userId) {

        Project project = getActiveProject(projectId);

        // Owner can view
        if (isOwner(project, userId)) {
            return project;
        }

        ProjectMember member = getMember(projectId, userId);

        // Editor and Viewer can view
        if (member != null &&
                (member.getRole() == ProjectMemberRole.EDITOR ||
                 member.getRole() == ProjectMemberRole.VIEWER)) {
            return project;
        }

        throw new ProjectAccessDeniedException(
                "You do not have permission to view this project");
    }

    // CHECK EDIT PERMISSION
    public Project requireEditAccess(Long projectId, Long userId) {

        log.info("========== TASK PERMISSION DEBUG ==========");

        Project project = getActiveProject(projectId);

        log.info("Project ID: {}", projectId);
        log.info("Project Owner ID: {}", project.getCreatedBy());
        log.info("Logged In User ID: {}", userId);
        log.info("Is Owner: {}", isOwner(project, userId));

        // Owner can edit
        if (isOwner(project, userId)) {
            log.info("OWNER ACCESS GRANTED");
            return project;
        }

        ProjectMember member = getMember(projectId, userId);

        log.info("Project Member: {}", member);

        // Editor can edit
        if (member != null &&
                member.getRole() == ProjectMemberRole.EDITOR) {

            log.info("EDITOR ACCESS GRANTED");
            return project;
        }

        log.error("EDIT ACCESS DENIED");

        throw new ProjectAccessDeniedException(
                "You do not have permission to edit this project");
    }

    // CHECK OWNER PERMISSION
    public Project requireOwnerAccess(Long projectId, Long userId) {

        Project project = getActiveProject(projectId);

        if (!isOwner(project, userId)) {
            throw new ProjectAccessDeniedException(
                    "Only the project owner can perform this operation");
        }

        return project;
    }

    // FIND ACTIVE PROJECT
    private Project getActiveProject(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ProjectNotFoundException("Project not found"));

        if (Boolean.TRUE.equals(project.getDeleted())) {
            throw new ProjectNotFoundException("Project not found");
        }

        return project;
    }

    // CHECK OWNER
    private boolean isOwner(Project project, Long userId) {
        return project.getCreatedBy().equals(userId);
    }

    // FIND PROJECT MEMBER
    private ProjectMember getMember(Long projectId, Long userId) {

        return memberRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElse(null);
    }
}
