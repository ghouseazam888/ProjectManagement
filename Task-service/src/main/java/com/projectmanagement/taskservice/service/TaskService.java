package com.projectmanagement.taskservice.service;

import java.util.List;

import com.projectmanagement.taskservice.dto.TaskRequest;
import com.projectmanagement.taskservice.dto.TaskResponse;
import com.projectmanagement.taskservice.dto.TaskStatusRequest;

public interface TaskService {

    TaskResponse createTask(TaskRequest request, Long userId);

    List<TaskResponse> getProjectTasks(Long projectId, Long userId);

    TaskResponse getTaskById(Long taskId, Long userId);

    TaskResponse updateTask(Long taskId, TaskRequest request, Long userId);

    TaskResponse updateTaskStatus(Long taskId, TaskStatusRequest request, Long userId);

    void deleteTask(Long taskId, Long userId);

    List<TaskResponse> getMyTasks(Long userId);

}