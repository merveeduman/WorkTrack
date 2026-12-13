package com.merve.worktrack.dto;

public class TaskSummaryDTO {

    private String title;
    private String status;

    public TaskSummaryDTO(String title, String status) {
        this.title = title;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }
}