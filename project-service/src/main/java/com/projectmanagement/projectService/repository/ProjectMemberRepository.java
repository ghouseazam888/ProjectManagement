package com.projectmanagement.projectService.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.projectmanagement.projectService.entity.ProjectMember;

@Repository
public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    // Get all members of a project
    List<ProjectMember> findAllByProjectId(Long projectId);

    // Check whether user is already a member
    boolean existsByProjectIdAndUserId(
            Long projectId, Long userId);

    // Find a particular member
    Optional<ProjectMember> findByProjectIdAndUserId(
            Long projectId, Long userId);

    // Get all projects shared with a user
    List<ProjectMember> findAllByUserId(Long userId);

    // Remove a member from a project
    void deleteByProjectIdAndUserId(
            Long projectId, Long userId);
    
    Optional<ProjectMember> findByIdAndProjectId(
            Long id, Long projectId);
}