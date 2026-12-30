package com.projectmanagement.taskservice.serviceImpl;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.projectmanagement.taskservice.exception.ProjectAccessDeniedException;
import com.projectmanagement.taskservice.exception.ProjectServiceException;
import com.projectmanagement.taskservice.service.ProjectClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectClientImpl implements ProjectClient {

    private final RestClient.Builder restClientBuilder;

    @Value("${project.service-url}")
    private String projectServiceUrl;

    @Override
    public void checkViewAccess(Long projectId, Long userId) {
        checkAccess(projectId, userId, "view");
    }

    @Override
    public void checkEditAccess(Long projectId, Long userId) {
        checkAccess(projectId, userId, "edit");
    }

    private void checkAccess(Long projectId, Long userId, String permission) {

        try {

            restClientBuilder.baseUrl(projectServiceUrl)
                    .build()
                    .get()
                    .uri("/api/projects/{projectId}/access/{permission}",
                            projectId, permission)
                    .header("X-User-Id", String.valueOf(userId))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 403
                    || ex.getStatusCode().value() == 404) {

                throw new ProjectAccessDeniedException(
                        "You do not have permission for this project");
            }

            throw new ProjectServiceException(
                    "Project Service request failed");
        }
    }
}
