
package com.projectmanagement.taskservice.serviceImpl;

import com.projectmanagement.taskservice.dto.NotificationRequest;
import com.projectmanagement.taskservice.service.NotificationClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationClientImpl implements NotificationClient {

    private final RestClient.Builder restClientBuilder;

    @Value("${notification.service-url}")
    private String notificationServiceUrl;

    @Value("${internal.service-key}")
    private String internalServiceKey;

    @Override
    public void sendNotification(NotificationRequest request) {

        try {

            restClientBuilder.build()
                    .post()
                    .uri(notificationServiceUrl + "/internal/notifications")
                    .header("X-INTERNAL-SERVICE-KEY", internalServiceKey)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {

            log.warn("Unable to send notification: {}",
                    exception.getMessage());
        }
    }
}
