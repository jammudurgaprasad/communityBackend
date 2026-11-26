package com.tcs.organizer.entity;

import java.time.LocalDateTime;

public class Organizer {
    private Long id;
    private String organizerType; // "USER" or "ORGANIZATION"
    private Long userId;
    private Long orgId;
    private LocalDateTime createdAt;

    public Organizer() {
        this.createdAt = LocalDateTime.now();
    }

    public Organizer(Long id, String organizerType, Long userId, Long orgId) {
        this.id = id;
        this.organizerType = organizerType;
        this.userId = userId;
        this.orgId = orgId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganizerType() {
        return organizerType;
    }

    public void setOrganizerType(String organizerType) {
        this.organizerType = organizerType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
