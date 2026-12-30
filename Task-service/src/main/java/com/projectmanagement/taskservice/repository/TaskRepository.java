package com.projectmanagement.taskservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projectmanagement.taskservice.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectIdAndDeletedFalse(Long projectId);

    List<Task> findByAssignedToUserIdAndDeletedFalse(Long userId);

    List<Task> findByCreatedByAndDeletedFalse(Long userId);

}