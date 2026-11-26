package com.tcs.eventregistration.dto;

import com.tcs.event.dto.EventResponse;

import java.time.LocalDateTime;

public class RegistrationResponse {
    private Long id;
    private Long event_id;
    private Long user_id;
    private EventResponse event;
    private String status;
    private LocalDateTime registration_date;
    private String citizen_name;
    private String email_id;
    private String phone_number;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEvent_id() { return event_id; }
    public void setEvent_id(Long event_id) { this.event_id = event_id; }
    public Long getUser_id() { return user_id; }
    public void setUser_id(Long user_id) { this.user_id = user_id; }
    public EventResponse getEvent() { return event; }
    public void setEvent(EventResponse event) { this.event = event; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRegistration_date() { return registration_date; }
    public void setRegistration_date(LocalDateTime registration_date) { this.registration_date = registration_date; }
    public String getCitizen_name() { return citizen_name; }
    public void setCitizen_name(String citizen_name) { this.citizen_name = citizen_name; }
    public String getEmail_id() { return email_id; }
    public void setEmail_id(String email_id) { this.email_id = email_id; }
    public String getPhone_number() { return phone_number; }
    public void setPhone_number(String phone_number) { this.phone_number = phone_number; }
}
