
package com.projectmanagement.taskservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequest {

    private Long userId;

    private Long projectId;

    private Long taskId;

    private String message;

    private String type;
}
