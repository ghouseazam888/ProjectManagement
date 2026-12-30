
package com.projectmanagement.projectService.controller;

import java.util.List;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.projectmanagement.projectService.dto.ProjectMemberRequest;
import com.projectmanagement.projectService.dto.ProjectMemberResponse;
import com.projectmanagement.projectService.security.AuthenticationUtil;
import com.projectmanagement.projectService.service.ProjectMemberService;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService memberService;
    private final AuthenticationUtil authenticationUtil;

    // ADD MEMBER
    @PostMapping
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectMemberRequest request) {

        Long userId = authenticationUtil.getCurrentUserId();

        ProjectMemberResponse response =
                memberService.addMember(projectId, request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET PROJECT MEMBERS
    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getProjectMembers(
            @PathVariable Long projectId) {

        Long userId = authenticationUtil.getCurrentUserId();

        return ResponseEntity.ok(
                memberService.getProjectMembers(projectId, userId));
    }

    // UPDATE MEMBER ROLE
    @PutMapping("/{memberId}")
    public ResponseEntity<ProjectMemberResponse> updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long memberId,
            @Valid @RequestBody ProjectMemberRequest request) {

        Long ownerId = authenticationUtil.getCurrentUserId();

        ProjectMemberResponse response =
                memberService.updateMemberRole(
                        projectId, memberId, request, ownerId);

        return ResponseEntity.ok(response);
    }

    // REMOVE MEMBER
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId) {

        Long ownerId = authenticationUtil.getCurrentUserId();

        memberService.removeMember(projectId, memberId, ownerId);

        return ResponseEntity.noContent().build();
    }
}
