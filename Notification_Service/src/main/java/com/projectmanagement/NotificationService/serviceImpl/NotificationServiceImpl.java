
package com.projectmanagement.NotificationService.serviceImpl;

import java.util.List;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projectmanagement.NotificationService.dto.NotificationRequest;
import com.projectmanagement.NotificationService.dto.NotificationResponse;
import com.projectmanagement.NotificationService.entity.Notification;
import com.projectmanagement.NotificationService.exception.NotificationNotFoundException;
import com.projectmanagement.NotificationService.repository.NotificationRepository;
import com.projectmanagement.NotificationService.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public NotificationResponse createNotification(NotificationRequest request) {

        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .projectId(request.getProjectId())
                .taskId(request.getTaskId())
                .message(request.getMessage())
                .type(request.getType())
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        NotificationResponse response = mapToResponse(savedNotification);

        // Send real-time notification to the specific user
        messagingTemplate.convertAndSendToUser(
                savedNotification.getUserId().toString(),
                "/queue/notifications",
                response
        );

        return response;
    }

    @Override
    public List<NotificationResponse> getMyNotifications(Long userId) {

        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<NotificationResponse> getUnreadNotifications(Long userId) {

        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {

        Notification notification = notificationRepository.findById(notificationId)
                .filter(item -> item.getUserId().equals(userId))
                .orElseThrow(() -> new NotificationNotFoundException(
                        "Notification not found"));

        notification.setRead(true);

        return mapToResponse(notificationRepository.save(notification));
    }

    @Override
    public void deleteNotification(Long notificationId, Long userId) {

        Notification notification = notificationRepository.findById(notificationId)
                .filter(item -> item.getUserId().equals(userId))
                .orElseThrow(() -> new NotificationNotFoundException(
                        "Notification not found"));

        notificationRepository.delete(notification);
    }

    private NotificationResponse mapToResponse(Notification notification) {

        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .projectId(notification.getProjectId())
                .taskId(notification.getTaskId())
                .message(notification.getMessage())
                .type(notification.getType())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
