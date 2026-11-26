package com.tcs.event.dto;

import com.tcs.organization.dto.OrganizationSummary;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private String full_description;
    private String category;
    private LocalDate date;
    private String start_time;
    private String end_time;
    private String location;
    private String image_url;
    private Integer capacity;
    private Integer available_slots;
    private Integer volunteer_slots;
    private LocalDate registration_deadline;
    private String pincode;
    private String registration_information;
    private boolean volunteers_allowed;
    private String event_status;
    private int current_registrations;
    private int current_volunteers;
    private boolean registration_open;
    private boolean volunteer_open;
    private Long organizer_id;
    private OrganizationSummary organization;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFull_description() { return full_description; }
    public void setFull_description(String full_description) { this.full_description = full_description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getStart_time() { return start_time; }
    public void setStart_time(String start_time) { this.start_time = start_time; }
    public String getEnd_time() { return end_time; }
    public void setEnd_time(String end_time) { this.end_time = end_time; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getAvailable_slots() { return available_slots; }
    public void setAvailable_slots(Integer available_slots) { this.available_slots = available_slots; }
    public Integer getVolunteer_slots() { return volunteer_slots; }
    public void setVolunteer_slots(Integer volunteer_slots) { this.volunteer_slots = volunteer_slots; }
    public LocalDate getRegistration_deadline() { return registration_deadline; }
    public void setRegistration_deadline(LocalDate registration_deadline) { this.registration_deadline = registration_deadline; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getRegistration_information() { return registration_information; }
    public void setRegistration_information(String registration_information) { this.registration_information = registration_information; }
    public boolean isVolunteers_allowed() { return volunteers_allowed; }
    public void setVolunteers_allowed(boolean volunteers_allowed) { this.volunteers_allowed = volunteers_allowed; }
    public String getEvent_status() { return event_status; }
    public void setEvent_status(String event_status) { this.event_status = event_status; }
    public int getCurrent_registrations() { return current_registrations; }
    public void setCurrent_registrations(int current_registrations) { this.current_registrations = current_registrations; }
    public int getCurrent_volunteers() { return current_volunteers; }
    public void setCurrent_volunteers(int current_volunteers) { this.current_volunteers = current_volunteers; }
    public boolean isRegistration_open() { return registration_open; }
    public void setRegistration_open(boolean registration_open) { this.registration_open = registration_open; }
    public boolean isVolunteer_open() { return volunteer_open; }
    public void setVolunteer_open(boolean volunteer_open) { this.volunteer_open = volunteer_open; }
    public Long getOrganizer_id() { return organizer_id; }
    public void setOrganizer_id(Long organizer_id) { this.organizer_id = organizer_id; }
    public OrganizationSummary getOrganization() { return organization; }
    public void setOrganization(OrganizationSummary organization) { this.organization = organization; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }
}
