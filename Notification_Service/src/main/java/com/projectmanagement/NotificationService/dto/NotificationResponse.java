
package com.projectmanagement.NotificationService.dto;

import java.time.LocalDateTime;

import com.projectmanagement.NotificationService.entity.NotificationType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationResponse {

    private Long id;

    private Long userId;

    private Long projectId;

    private Long taskId;

    private String message;

    private NotificationType type;

    private boolean read;

    private LocalDateTime createdAt;
}
