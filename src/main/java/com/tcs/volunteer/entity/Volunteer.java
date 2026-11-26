package com.tcs.volunteer.entity;

import java.time.LocalDateTime;

public class Volunteer {
    private Long id;
    private Long eventId;
    private Long userId;
    private String message;
    private String volunteerStatus; // PENDING, ACCEPTED, REJECTED, WITHDRAWN
    private LocalDateTime applicationDate;
    private LocalDateTime updatedAt;

    public Volunteer() {
        this.applicationDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.volunteerStatus = "PENDING";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getVolunteerStatus() { return volunteerStatus; }
    public void setVolunteerStatus(String volunteerStatus) { this.volunteerStatus = volunteerStatus; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
