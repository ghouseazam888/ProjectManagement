
package com.projectmanagement.projectService.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;

    private String name;

    private String description;

    private String status;

    private LocalDate startDate;

    private LocalDate endDate;

    private Long createdBy;

    private LocalDateTime createdAt;
}
