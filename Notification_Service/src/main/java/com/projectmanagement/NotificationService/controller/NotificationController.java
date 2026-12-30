
package com.projectmanagement.NotificationService.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.*;

import com.projectmanagement.NotificationService.dto.NotificationRequest;
import com.projectmanagement.NotificationService.dto.NotificationResponse;
import com.projectmanagement.NotificationService.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // Create notification
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse createNotification(
            @Valid @RequestBody NotificationRequest request) {

        return notificationService.createNotification(request);
    }

    // Get all notifications of logged-in user
    @GetMapping
    public List<NotificationResponse> getMyNotifications(
            @RequestHeader("X-User-Id") Long userId) {

        return notificationService.getMyNotifications(userId);
    }

    // Get unread notifications
    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            @RequestHeader("X-User-Id") Long userId) {

        return notificationService.getUnreadNotifications(userId);
    }

    // Mark notification as read
    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            @RequestHeader("X-User-Id") Long userId) {

        return notificationService.markAsRead(notificationId, userId);
    }

    // Delete notification
    @DeleteMapping("/{notificationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable Long notificationId,
            @RequestHeader("X-User-Id") Long userId) {

        notificationService.deleteNotification(notificationId, userId);
    }
}
