package com.tcs.volunteer.dto;

public class VolunteerApplyRequest {
    private Long event_id;
    private String message;
    private String status;

    public Long getEvent_id() { return event_id; }
    public void setEvent_id(Long event_id) { this.event_id = event_id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
