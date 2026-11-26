package com.tcs.eventregistration.controller;

import com.tcs.common.ApiResponse;
import com.tcs.eventregistration.dto.RegistrationResponse;
import com.tcs.eventregistration.service.EventRegistrationService;
import com.tcs.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EventRegistrationController {

    private final EventRegistrationService service;

    public EventRegistrationController(EventRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/events/{eventId}/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> registerForEvent(@PathVariable Long eventId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registered successfully", service.registerForEvent(eventId)));
    }

    @PostMapping("/registrations")
    public ResponseEntity<ApiResponse<RegistrationResponse>> registerPost(@RequestBody Map<String, Long> payload) {
        Long eventId = payload.get("eventId");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registered successfully", service.registerForEvent(eventId)));
    }

    @GetMapping("/registrations/my")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getMyRegistrations() {
        Long userId = CurrentUser.getId();
        if (userId == null) return ResponseEntity.ok(ApiResponse.ok("No session", List.of()));
        return ResponseEntity.ok(ApiResponse.ok("Registrations retrieved", service.getUserRegistrations(userId)));
    }

    @GetMapping("/registrations/event/{eventId}")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getEventParticipants(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.ok("Participants list", service.getEventParticipants(eventId)));
    }

    @DeleteMapping("/registrations/{id}")
    public ResponseEntity<ApiResponse<String>> cancelRegistration(@PathVariable Long id) {
        service.cancelRegistration(id);
        return ResponseEntity.ok(ApiResponse.ok("Registration cancelled", "CANCELLED"));
    }
}
