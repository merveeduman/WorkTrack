
package com.merve.worktrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateTaskRequest {

    @NotBlank(message = "Görev başlığı boş bırakılamaz.")
@Size(max = 100, message = "Görev başlığı en fazla 100 karakter olabilir.")
private String title;

    private String description;

    @NotBlank(message = "Görev durumu boş olamaz.")
    private String status;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
