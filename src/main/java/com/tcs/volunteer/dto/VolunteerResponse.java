package com.tcs.volunteer.dto;

import com.tcs.event.dto.EventResponse;

import java.time.LocalDateTime;

public class VolunteerResponse {
    private Long id;
    private Long event_id;
    private Long user_id;
    private String user_name;
    private String user_email;
    private String message;
    private String status;
    private LocalDateTime application_date;
    private EventResponse event;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEvent_id() { return event_id; }
    public void setEvent_id(Long event_id) { this.event_id = event_id; }
    public Long getUser_id() { return user_id; }
    public void setUser_id(Long user_id) { this.user_id = user_id; }
    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }
    public String getUser_email() { return user_email; }
    public void setUser_email(String user_email) { this.user_email = user_email; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getApplication_date() { return application_date; }
    public void setApplication_date(LocalDateTime application_date) { this.application_date = application_date; }
    public EventResponse getEvent() { return event; }
    public void setEvent(EventResponse event) { this.event = event; }
}
