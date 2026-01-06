package com.example.yourapplication4inscription.models;

import com.google.gson.annotations.SerializedName;

/**
 * Model representing the status of a student's application.
 * Matches the JSON structure returned by the Laravel API.
 */
public class ApplicationStatus {
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("updated_at")
    private String updatedAt;

    // Default constructor
    public ApplicationStatus() {}

    public ApplicationStatus(String status, String message, String updatedAt) {
        this.status = status;
        this.message = message;
        this.updatedAt = updatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
