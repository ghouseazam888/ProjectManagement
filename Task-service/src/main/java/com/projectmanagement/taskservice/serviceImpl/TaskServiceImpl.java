
package com.projectmanagement.taskservice.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projectmanagement.taskservice.dto.TaskRequest;
import com.projectmanagement.taskservice.dto.TaskResponse;
import com.projectmanagement.taskservice.dto.TaskStatusRequest;
import com.projectmanagement.taskservice.dto.NotificationRequest;

import com.projectmanagement.taskservice.entity.Task;
import com.projectmanagement.taskservice.entity.TaskPriority;
import com.projectmanagement.taskservice.entity.TaskStatus;

import com.projectmanagement.taskservice.exception.TaskNotFoundException;
import com.projectmanagement.taskservice.exception.ProjectAccessDeniedException;

import com.projectmanagement.taskservice.repository.TaskRepository;

import com.projectmanagement.taskservice.service.TaskService;
import com.projectmanagement.taskservice.service.ProjectClient;
import com.projectmanagement.taskservice.service.NotificationClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectClient projectClient;
    private final NotificationClient notificationClient;

    @Override
    public TaskResponse createTask(TaskRequest request, Long userId) {

        projectClient.checkEditAccess(request.getProjectId(), userId);

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .projectId(request.getProjectId())
                .assignedToUserId(request.getAssignedToUserId())
                .priority(request.getPriority() == null
                        ? TaskPriority.MEDIUM : request.getPriority())
                .status(TaskStatus.TODO)
                .createdBy(userId)
                .dueDate(request.getDueDate())
                .deleted(false)
                .build();

        Task savedTask = taskRepository.save(task);

        if (savedTask.getAssignedToUserId() != null) {

            NotificationRequest notification = new NotificationRequest();

            notification.setUserId(savedTask.getAssignedToUserId());
            notification.setProjectId(savedTask.getProjectId());
            notification.setTaskId(savedTask.getId());
            notification.setMessage(
                    "You have been assigned a new task: "
                            + savedTask.getTitle());
            notification.setType("TASK_ASSIGNED");

            notificationClient.sendNotification(notification);
        }

        return mapToResponse(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getProjectTasks(Long projectId, Long userId) {

        projectClient.checkViewAccess(projectId, userId);

        return taskRepository.findByProjectIdAndDeletedFalse(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long taskId, Long userId) {

        Task task = getActiveTask(taskId);

        projectClient.checkViewAccess(task.getProjectId(), userId);

        return mapToResponse(task);
    }

    @Override
    public TaskResponse updateTask(
            Long taskId, TaskRequest request, Long userId) {

        Task task = getActiveTask(taskId);

        projectClient.checkEditAccess(task.getProjectId(), userId);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setAssignedToUserId(request.getAssignedToUserId());
        task.setPriority(request.getPriority() == null
                ? TaskPriority.MEDIUM : request.getPriority());
        task.setDueDate(request.getDueDate());

        return mapToResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse updateTaskStatus(
            Long taskId, TaskStatusRequest request, Long userId) {

        Task task = getActiveTask(taskId);

        projectClient.checkEditAccess(task.getProjectId(), userId);

        task.setStatus(request.getStatus());

        Task savedTask = taskRepository.save(task);

        if (savedTask.getAssignedToUserId() != null) {

            NotificationRequest notification = new NotificationRequest();

            notification.setUserId(savedTask.getAssignedToUserId());
            notification.setProjectId(savedTask.getProjectId());
            notification.setTaskId(savedTask.getId());
            notification.setMessage(
                    "Task status updated to "
                            + savedTask.getStatus()
                            + ": " + savedTask.getTitle());
            notification.setType("TASK_STATUS_UPDATED");

            notificationClient.sendNotification(notification);
        }

        return mapToResponse(savedTask);
    }

    @Override
    public void deleteTask(Long taskId, Long userId) {

        Task task = getActiveTask(taskId);

        projectClient.checkEditAccess(task.getProjectId(), userId);

        task.setDeleted(true);
        taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyTasks(Long userId) {

        return taskRepository.findByAssignedToUserIdAndDeletedFalse(userId)
                .stream()
                .filter(task -> {
                    try {
                        projectClient.checkViewAccess(task.getProjectId(), userId);
                        return true;
                    } catch (ProjectAccessDeniedException ex) {
                        return false;
                    }
                })
                .map(this::mapToResponse)
                .toList();
    }

    private Task getActiveTask(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(
                        "Task not found with ID: " + taskId));

        if (task.isDeleted()) {
            throw new TaskNotFoundException("Task not found");
        }

        return task;
    }

    private TaskResponse mapToResponse(Task task) {

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .projectId(task.getProjectId())
                .assignedToUserId(task.getAssignedToUserId())
                .createdBy(task.getCreatedBy())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
