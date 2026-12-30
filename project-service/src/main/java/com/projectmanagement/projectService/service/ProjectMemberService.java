package com.projectmanagement.projectService.service;

import java.util.List;

import com.projectmanagement.projectService.dto.ProjectMemberRequest;
import com.projectmanagement.projectService.dto.ProjectMemberResponse;

public interface ProjectMemberService {

    ProjectMemberResponse addMember(
            Long projectId, ProjectMemberRequest request, Long ownerId);

    List<ProjectMemberResponse> getProjectMembers(
            Long projectId, Long userId);

    ProjectMemberResponse updateMemberRole(
            Long projectId, Long memberId,
            ProjectMemberRequest request, Long ownerId);

    void removeMember(
            Long projectId, Long memberId, Long ownerId);
}