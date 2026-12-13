package com.merve.worktrack.dto;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private String status;
    private Long userId;

    public TaskResponse(Long id, String title,
                        String description, String status,
                        Long userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public Long getUserId() {
        return userId;
    }
}