package com.example.smartComplaint.dto;

import jakarta.validation.constraints.NotBlank;

public class ComplaintRequest {

    @NotBlank
    private String category;

    @NotBlank
    private String description;

    @NotBlank
    private String priority;

    private Long userId; // who is raising complaint

    public @NotBlank String getCategory() {
        return category;
    }

    public void setCategory(@NotBlank String category) {
        this.category = category;
    }

    public @NotBlank String getDescription() {
        return description;
    }

    public void setDescription(@NotBlank String description) {
        this.description = description;
    }

    public @NotBlank String getPriority() {
        return priority;
    }

    public void setPriority(@NotBlank String priority) {
        this.priority = priority;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
