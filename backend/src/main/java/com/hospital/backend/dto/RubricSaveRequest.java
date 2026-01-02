package com.hospital.backend.dto;

import java.util.List;

public class RubricSaveRequest {
    private Long assignmentId;
    private String title;
    private String description;
    private List<RubricItemRequest> items;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<RubricItemRequest> getItems() {
        return items;
    }

    public void setItems(List<RubricItemRequest> items) {
        this.items = items;
    }
}
