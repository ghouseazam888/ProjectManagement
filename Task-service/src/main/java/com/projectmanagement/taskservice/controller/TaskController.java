package com.projectmanagement.taskservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.*;

import com.projectmanagement.taskservice.dto.TaskRequest;
import com.projectmanagement.taskservice.dto.TaskResponse;
import com.projectmanagement.taskservice.dto.TaskStatusRequest;
import com.projectmanagement.taskservice.service.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest request,
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.createTask(request, userId);
    }

    @GetMapping("/project/{projectId}")
    public List<TaskResponse> getProjectTasks(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.getProjectTasks(projectId, userId);
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTaskById(
            @PathVariable Long taskId,
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.getTaskById(taskId, userId);
    }

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request,
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.updateTask(taskId, request, userId);
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusRequest request,
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.updateTaskStatus(taskId, request, userId);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable Long taskId,
            @RequestHeader("X-User-Id") Long userId) {

        taskService.deleteTask(taskId, userId);
    }

    @GetMapping("/my-tasks")
    public List<TaskResponse> getMyTasks(
            @RequestHeader("X-User-Id") Long userId) {

        return taskService.getMyTasks(userId);
    }
}