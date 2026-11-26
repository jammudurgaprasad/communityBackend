package com.tcs.event.controller;

import com.tcs.common.ApiResponse;
import com.tcs.event.dto.EventCreateRequest;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.dto.EventUpdateRequest;
import com.tcs.event.entity.Event;
import com.tcs.event.service.EventService;
import com.tcs.security.RequireRoles;
import com.tcs.common.Role;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponse>>> getEvents(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "pincode", required = false) String pincode) {
        return ResponseEntity.ok(ApiResponse.ok("Events", eventService.getAllEvents(category, search, pincode)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getMyEvents() {
        return ResponseEntity.ok(ApiResponse.ok("My events", eventService.getMyEvents()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event details", eventService.getEventById(id)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> createEventMultipart(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "full_description", required = false) String fullDescription,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "start_time", required = false) String startTime,
            @RequestParam(value = "end_time", required = false) String endTime,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "capacity", required = false) Integer capacity,
            @RequestParam(value = "available_slots", required = false) Integer availableSlots,
            @RequestParam(value = "volunteer_slots", required = false) Integer volunteerSlots,
            @RequestParam(value = "registration_deadline", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationDeadline,
            @RequestParam(value = "pincode", required = false) String pincode,
            @RequestParam(value = "registration_information", required = false) String registrationInformation,
            @RequestParam(value = "volunteers_allowed", required = false, defaultValue = "false") boolean volunteersAllowed,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "cover", required = false) MultipartFile cover) {

        EventCreateRequest req = buildRequest(title, description, fullDescription, category, date,
                startTime, endTime, location, capacity, availableSlots, volunteerSlots, registrationDeadline, pincode,
                registrationInformation, volunteersAllowed);
        MultipartFile picture = (image != null && !image.isEmpty()) ? image : cover;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Event submitted for admin approval", eventService.createEvent(req, picture)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(@RequestBody EventCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Event created successfully", eventService.createEvent(req, null)));
    }

    @PutMapping("/{id}")
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(@PathVariable Long id,
                                                                  @RequestBody EventUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Event updated", eventService.updateEvent(id, req)));
    }

    @PostMapping("/{id}/cancel")
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> cancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Event cancelled. Existing registrations were preserved.", eventService.cancelEvent(id)));
    }

    @DeleteMapping("/{id}")
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> deleteOrCancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event cancelled", eventService.cancelEvent(id)));
    }

    @PostMapping("/{id}/image")
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER, Role.ADMIN})
    public ResponseEntity<ApiResponse<EventResponse>> uploadImage(@PathVariable Long id,
                                                                  @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Event image updated", eventService.uploadImage(id, file)));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        byte[] data = eventService.getImageData(id);
        if (data == null || data.length == 0) return ResponseEntity.notFound().build();
        String mime = eventService.getImageMimeType(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mime != null ? mime : "image/jpeg")
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(data);
    }

    private EventCreateRequest buildRequest(String title, String description, String fullDescription, String category,
                                            LocalDate date, String startTime, String endTime, String location,
                                            Integer capacity, Integer availableSlots, Integer volunteerSlots,
                                            LocalDate registrationDeadline, String pincode,
                                            String registrationInformation, boolean volunteersAllowed) {
        EventCreateRequest req = new EventCreateRequest();
        req.setTitle(title);
        req.setDescription(description);
        req.setFull_description(fullDescription);
        req.setCategory(category);
        req.setDate(date);
        req.setStart_time(startTime);
        req.setEnd_time(endTime);
        req.setLocation(location);
        req.setCapacity(capacity);
        req.setAvailable_slots(availableSlots);
        req.setVolunteer_slots(volunteerSlots);
        req.setRegistration_deadline(registrationDeadline);
        req.setPincode(pincode);
        req.setRegistration_information(registrationInformation);
        req.setVolunteers_allowed(volunteersAllowed);
        return req;
    }
}
