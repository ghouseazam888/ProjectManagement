
package com.projectmanagement.projectService.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectPageResponse {

    private List<ProjectResponse> projects;

    private int currentPage;

    private int totalPages;

    private long totalElements;

    private int pageSize;

    private boolean first;

    private boolean last;
}
