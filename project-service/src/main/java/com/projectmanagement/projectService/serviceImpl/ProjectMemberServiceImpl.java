
package com.projectmanagement.projectService.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.projectmanagement.projectService.dto.ProjectMemberRequest;
import com.projectmanagement.projectService.dto.ProjectMemberResponse;
import com.projectmanagement.projectService.entity.Project;
import com.projectmanagement.projectService.entity.ProjectMember;
import com.projectmanagement.projectService.entity.ProjectMemberRole;
import com.projectmanagement.projectService.repository.ProjectMemberRepository;
import com.projectmanagement.projectService.security.ProjectAuthorizationService;
import com.projectmanagement.projectService.service.ProjectMemberService;

@Service
@RequiredArgsConstructor
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private final ProjectMemberRepository memberRepository;
    private final ProjectAuthorizationService authorizationService;

    // ADD MEMBER - OWNER ONLY
    @Override
    public ProjectMemberResponse addMember(
            Long projectId,
            ProjectMemberRequest request,
            Long ownerId) {

        Project project =
                authorizationService.requireOwnerAccess(projectId, ownerId);

        if (request.getRole() == ProjectMemberRole.OWNER) {
            throw new IllegalArgumentException(
                    "OWNER role cannot be assigned to a member");
        }

        if (project.getCreatedBy().equals(request.getUserId())) {
            throw new IllegalArgumentException(
                    "Project owner is already the owner");
        }

        if (memberRepository.existsByProjectIdAndUserId(
                projectId, request.getUserId())) {
            throw new IllegalArgumentException(
                    "User is already a project member");
        }

        ProjectMember member = ProjectMember.builder()
                .project(project)
                .userId(request.getUserId())
                .role(request.getRole())
                .build();

        return mapToResponse(memberRepository.save(member));
    }

    // GET MEMBERS - OWNER, EDITOR OR VIEWER
    @Override
    public List<ProjectMemberResponse> getProjectMembers(
            Long projectId, Long userId) {

        authorizationService.requireViewAccess(projectId, userId);

        return memberRepository.findAllByProjectId(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE MEMBER ROLE - OWNER ONLY
    @Override
    public ProjectMemberResponse updateMemberRole(
            Long projectId,
            Long memberId,
            ProjectMemberRequest request,
            Long ownerId) {

        authorizationService.requireOwnerAccess(projectId, ownerId);

        if (request.getRole() == ProjectMemberRole.OWNER) {
            throw new IllegalArgumentException(
                    "OWNER role cannot be assigned to a member");
        }

        ProjectMember member = memberRepository
                .findByIdAndProjectId(memberId, projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project member not found"));

        member.setRole(request.getRole());

        return mapToResponse(memberRepository.save(member));
    }

    // REMOVE MEMBER - OWNER ONLY
    @Override
    public void removeMember(
            Long projectId, Long memberId, Long ownerId) {

        authorizationService.requireOwnerAccess(projectId, ownerId);

        ProjectMember member = memberRepository
                .findByIdAndProjectId(memberId, projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project member not found"));

        memberRepository.delete(member);
    }

    // ENTITY TO DTO
    private ProjectMemberResponse mapToResponse(ProjectMember member) {

        return ProjectMemberResponse.builder()
                .id(member.getId())
                .projectId(member.getProject().getId())
                .userId(member.getUserId())
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
                .build();
    }
}
