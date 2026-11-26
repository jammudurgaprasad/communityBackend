package com.tcs.admin.controller;

import com.tcs.admin.service.AdminEventService;
import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.service.EventService;
import com.tcs.security.RequireRoles;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/events")
@RequireRoles(Role.ADMIN)
public class AdminEventController {

    private final AdminEventService adminEventService;
    private final EventService eventService;

    public AdminEventController(AdminEventService adminEventService, EventService eventService) {
        this.adminEventService = adminEventService;
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponse>>> getAllEvents() {
        return ResponseEntity.ok(ApiResponse.ok("Events list", adminEventService.getAllEvents()));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<EventResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event approved", adminEventService.approveEvent(id)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<EventResponse>> reject(@PathVariable Long id,
                                                            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : "Event does not meet the platform standards";
        return ResponseEntity.ok(ApiResponse.ok("Event rejected", adminEventService.rejectEvent(id, reason)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<EventResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Event cancelled. Registrations preserved.",
                eventService.cancelEvent(id)));
    }
}
