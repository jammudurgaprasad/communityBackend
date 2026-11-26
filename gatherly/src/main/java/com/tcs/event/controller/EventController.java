package com.tcs.event.controller;

import com.tcs.common.ApiResponse;
import com.tcs.event.dto.EventCreateRequest;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.dto.EventUpdateRequest;
import com.tcs.event.entity.Event;
import com.tcs.event.service.EventService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getEvents(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search) {
        return ResponseEntity.ok(eventService.getAllEvents(category, status, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event details", eventService.getEventById(id)));
    }

    @GetMapping("/my-events")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getMyEvents() {
        return ResponseEntity.ok(ApiResponse.ok("Organizer's events", eventService.getMyEvents()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(@RequestBody EventCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Event created successfully", eventService.createEvent(req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(@PathVariable Long id, @RequestBody EventUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Event updated successfully", eventService.updateEvent(id, req)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<EventResponse>> cancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event cancelled successfully. Attendees notified.", eventService.cancelEvent(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> deleteOrCancelEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event cancelled successfully", eventService.cancelEvent(id)));
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadEventImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {
        eventService.updateEventImageData(id, file.getBytes(), file.getContentType());
        return ResponseEntity.ok(ApiResponse.ok("Event image stored directly in database", "/api/events/" + id + "/image"));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getEventImage(@PathVariable Long id) {
        Event event = eventService.getRaw(id);
        if (event.getEventImageData() == null) return ResponseEntity.notFound().build();
        String mime = event.getEventImageMimeType() != null ? event.getEventImageMimeType() : "image/jpeg";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mime)
                .body(event.getEventImageData());
    }
}
