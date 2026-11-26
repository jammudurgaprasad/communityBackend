package com.tcs.eventregistration.controller;

import com.tcs.common.ApiResponse;
import com.tcs.eventregistration.dto.RegistrationResponse;
import com.tcs.eventregistration.service.EventRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class EventRegistrationController {

    private final EventRegistrationService registrationService;

    public EventRegistrationController(EventRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getMyRegistrations() {
        return ResponseEntity.ok(ApiResponse.ok("My registrations", registrationService.getMyRegistrations()));
    }

    @GetMapping("/organization")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getOrganizationRegistrations() {
        return ResponseEntity.ok(ApiResponse.ok("Registrations",
                registrationService.getOrganizationRegistrations()));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getEventRegistrations(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.ok("Event registrations",
                registrationService.getEventRegistrations(eventId)));
    }

    @PostMapping("/{eventId}")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@PathVariable Long eventId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registered for the event", registrationService.register(eventId)));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long eventId) {
        registrationService.cancelMyRegistration(eventId);
        return ResponseEntity.ok(ApiResponse.ok("Registration cancelled", null));
    }
}
