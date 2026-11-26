package com.tcs.report.dto;

import java.time.LocalDateTime;

public class ReportResponse {
    private Long id;
    private String subject;
    private String description;
    private String category;
    private String status;
    private Long submitted_by_id;
    private String submitted_by;
    private Long event_id;
    private String event_title;
    private String event_status;
    private String image_url;
    private String resolution;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getSubmitted_by_id() { return submitted_by_id; }
    public void setSubmitted_by_id(Long submitted_by_id) { this.submitted_by_id = submitted_by_id; }
    public String getSubmitted_by() { return submitted_by; }
    public void setSubmitted_by(String submitted_by) { this.submitted_by = submitted_by; }
    public Long getEvent_id() { return event_id; }
    public void setEvent_id(Long event_id) { this.event_id = event_id; }
    public String getEvent_title() { return event_title; }
    public void setEvent_title(String event_title) { this.event_title = event_title; }
    public String getEvent_status() { return event_status; }
    public void setEvent_status(String event_status) { this.event_status = event_status; }
    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }
}
