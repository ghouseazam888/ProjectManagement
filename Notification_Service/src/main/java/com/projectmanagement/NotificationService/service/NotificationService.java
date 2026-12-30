
package com.projectmanagement.NotificationService.service;

import java.util.List;

import com.projectmanagement.NotificationService.dto.NotificationRequest;
import com.projectmanagement.NotificationService.dto.NotificationResponse;

public interface NotificationService {

    NotificationResponse createNotification(NotificationRequest request);

    List<NotificationResponse> getMyNotifications(Long userId);

    List<NotificationResponse> getUnreadNotifications(Long userId);

    NotificationResponse markAsRead(Long notificationId, Long userId);

    void deleteNotification(Long notificationId, Long userId);
}
