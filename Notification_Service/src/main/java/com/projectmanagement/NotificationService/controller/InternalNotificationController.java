
package com.projectmanagement.NotificationService.controller;

import com.projectmanagement.NotificationService.dto.NotificationRequest;
import com.projectmanagement.NotificationService.dto.NotificationResponse;
import com.projectmanagement.NotificationService.security.InternalServiceKeyValidator;
import com.projectmanagement.NotificationService.service.NotificationService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/notifications")
@RequiredArgsConstructor
public class InternalNotificationController {

    private final NotificationService notificationService;

    private final InternalServiceKeyValidator keyValidator;

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(

            @RequestHeader("X-INTERNAL-SERVICE-KEY") String secretKey,

            @Valid @RequestBody NotificationRequest request) {

        if (!keyValidator.isValid(secretKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        NotificationResponse response =
                notificationService.createNotification(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
