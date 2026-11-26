package com.tcs.event.dto;

import java.time.LocalDate;

public class EventUpdateRequest {
    private String title;
    private String description;
    private String full_description;
    private String category;
    private LocalDate date;
    private String start_time;
    private String end_time;
    private String location;
    private Integer capacity;
    private Integer available_slots;
    private Integer volunteer_slots;
    private LocalDate registration_deadline;
    private String pincode;
    private String registration_information;
    private Boolean volunteers_allowed;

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
    public Boolean getVolunteers_allowed() { return volunteers_allowed; }
    public void setVolunteers_allowed(Boolean volunteers_allowed) { this.volunteers_allowed = volunteers_allowed; }
}
