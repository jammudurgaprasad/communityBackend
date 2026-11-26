package com.tcs.event.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Event {
    private Long id;
    private String title;
    private String description;
    private String fullDescription;
    private String category;
    private LocalDate eventDate;
    private String startTime;
    private String endTime;
    private String location;
    private Integer capacity;
    private Integer availableSlots;
    private Integer volunteerSlots;
    private LocalDate registrationDeadline;
    private String pincode;
    private String registrationInformation;
    private boolean volunteersAllowed;
    private byte[] imageData;
    private String imageMimeType;
    private Long organizerId;
    private String eventStatus; // ACTIVE, CANCELLED, COMPLETED, PENDING, REJECTED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Event() {
        this.eventStatus = "ACTIVE";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFullDescription() { return fullDescription; }
    public void setFullDescription(String fullDescription) { this.fullDescription = fullDescription; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(Integer availableSlots) { this.availableSlots = availableSlots; }
    public Integer getVolunteerSlots() { return volunteerSlots; }
    public void setVolunteerSlots(Integer volunteerSlots) { this.volunteerSlots = volunteerSlots; }
    public LocalDate getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDate registrationDeadline) { this.registrationDeadline = registrationDeadline; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getRegistrationInformation() { return registrationInformation; }
    public void setRegistrationInformation(String registrationInformation) { this.registrationInformation = registrationInformation; }
    public boolean isVolunteersAllowed() { return volunteersAllowed; }
    public void setVolunteersAllowed(boolean volunteersAllowed) { this.volunteersAllowed = volunteersAllowed; }
    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }
    public String getImageMimeType() { return imageMimeType; }
    public void setImageMimeType(String imageMimeType) { this.imageMimeType = imageMimeType; }
    public Long getOrganizerId() { return organizerId; }
    public void setOrganizerId(Long organizerId) { this.organizerId = organizerId; }
    public String getEventStatus() { return eventStatus; }
    public void setEventStatus(String eventStatus) { this.eventStatus = eventStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
