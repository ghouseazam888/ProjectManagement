
package com.projectmanagement.projectService.service;

import com.projectmanagement.projectService.dto.NotificationRequest;

public interface NotificationClient {

    void sendNotification(NotificationRequest request);
}
