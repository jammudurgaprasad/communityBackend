package com.tcs.volunteer.controller;

import com.tcs.common.ApiResponse;
import com.tcs.volunteer.dto.VolunteerApplyRequest;
import com.tcs.volunteer.dto.VolunteerResponse;
import com.tcs.volunteer.service.VolunteerService;
import org.springframework.http.HttpStatus;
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
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                "Volunteer application submitted", service.applyToVolunteer(req.getEvent_id(), req.getMessage())));
    }

    @PostMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<VolunteerResponse>> applyByEventId(@PathVariable Long eventId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Volunteer application submitted", service.applyToVolunteer(eventId)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<VolunteerResponse>>> getMyVolunteering() {
        return ResponseEntity.ok(ApiResponse.ok("Volunteered events", service.getMyVolunteering()));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<VolunteerResponse>>> getEventVolunteers(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.ok("Event volunteers", service.getEventVolunteers(eventId)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<VolunteerResponse>> updateStatus(@PathVariable Long id,
                                                                      @RequestBody VolunteerApplyRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Volunteer status updated", service.updateStatus(id, req.getStatus())));
    }
}
