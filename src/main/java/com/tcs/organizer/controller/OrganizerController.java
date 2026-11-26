package com.tcs.organizer.controller;

import com.tcs.common.ApiResponse;
import com.tcs.organizer.dto.OrganizerResponse;
import com.tcs.organizer.service.OrganizerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizers")
public class OrganizerController {

    private final OrganizerService organizerService;

    public OrganizerController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrganizerResponse>>> getAllOrganizers() {
        return ResponseEntity.ok(ApiResponse.ok("All organizers", organizerService.getAllOrganizers()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrganizerResponse>> getOrganizerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organizer details", organizerService.getOrganizerById(id)));
    }
}
