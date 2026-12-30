
package com.projectmanagement.projectService.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.projectmanagement.projectService.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // OWNED PROJECTS
    List<Project> findAllByCreatedByAndDeletedFalse(Long createdBy);

    Optional<Project> findByIdAndCreatedByAndDeletedFalse(
            Long id, Long createdBy);

    Optional<Project> findByIdAndCreatedByAndDeletedTrue(
            Long id, Long createdBy);

    boolean existsByNameAndCreatedByAndDeletedFalse(
            String name, Long createdBy);

    boolean existsByNameAndCreatedByAndIdNotAndDeletedFalse(
            String name, Long createdBy, Long id);

    Page<Project> findAllByCreatedByAndDeletedFalse(
            Long createdBy, Pageable pageable);

    Page<Project> findByCreatedByAndNameContainingIgnoreCaseAndDeletedFalse(
            Long createdBy, String name, Pageable pageable);

    List<Project> findAllByCreatedByAndDeletedTrue(Long createdBy);

    // ALL PROJECTS ACCESSIBLE TO A USER
    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN ProjectMember pm ON pm.project.id = p.id
            WHERE p.deleted = false
            AND (p.createdBy = :userId OR pm.userId = :userId)
            """)
    List<Project> findAllAccessibleProjects(
            @Param("userId") Long userId);

    // PAGINATION OF OWNED AND SHARED PROJECTS
    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN ProjectMember pm ON pm.project.id = p.id
            WHERE p.deleted = false
            AND (p.createdBy = :userId OR pm.userId = :userId)
            """)
    Page<Project> findAccessibleProjects(
            @Param("userId") Long userId,
            Pageable pageable);

    // SEARCH OWNED AND SHARED PROJECTS
    @Query("""
            SELECT DISTINCT p
            FROM Project p
            LEFT JOIN ProjectMember pm ON pm.project.id = p.id
            WHERE p.deleted = false
            AND (p.createdBy = :userId OR pm.userId = :userId)
            AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Project> searchAccessibleProjects(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
