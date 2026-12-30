
package com.projectmanagement.taskservice.service;

import com.projectmanagement.taskservice.dto.NotificationRequest;

public interface NotificationClient {

    void sendNotification(NotificationRequest request);
}
