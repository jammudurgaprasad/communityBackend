package com.tcs.admin.entity;

import java.time.LocalDateTime;

public class ActivityLog {
    private Long id;
    private String action;
    private String actor;
    private String details;
    private LocalDateTime created_at;

    public ActivityLog() {
        this.created_at = LocalDateTime.now();
    }

    public ActivityLog(String action, String actor, String details) {
        this.action = action;
        this.actor = actor;
        this.details = details;
        this.created_at = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
}
