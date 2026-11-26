package com.tcs.volunteer.controller;

import com.tcs.common.ApiResponse;
import com.tcs.security.CurrentUser;
import com.tcs.volunteer.dto.VolunteerApplyRequest;
import com.tcs.volunteer.dto.VolunteerResponse;
import com.tcs.volunteer.service.VolunteerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/volunteers")
public class VolunteerController {

    private final VolunteerService service;

    public VolunteerController(VolunteerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VolunteerResponse>> apply(@RequestBody VolunteerApplyRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Volunteer application submitted", service.applyToVolunteer(req.getEventId())));
    }

    @PostMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<VolunteerResponse>> applyByEventId(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.ok("Volunteer application submitted", service.applyToVolunteer(eventId)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<VolunteerResponse>>> getMyVolunteering() {
        Long userId = CurrentUser.getId();
        if (userId == null) return ResponseEntity.ok(ApiResponse.ok("No session", List.of()));
        return ResponseEntity.ok(ApiResponse.ok("Volunteered events", service.getUserVolunteering(userId)));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<VolunteerResponse>>> getEventVolunteers(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.ok("Event volunteers", service.getEventVolunteers(eventId)));
    }
}
