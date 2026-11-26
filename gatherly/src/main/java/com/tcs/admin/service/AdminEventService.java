package com.tcs.admin.service;

import com.tcs.common.Status.EventStatus;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.entity.Event;
import com.tcs.event.exception.EventNotFoundException;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminEventService {

    private final EventRepository eventRepository;
    private final EventService eventService;
    private final AdminDashboardService dashboardService;

    public AdminEventService(EventRepository eventRepository, EventService eventService, AdminDashboardService dashboardService) {
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.dashboardService = dashboardService;
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream().map(eventService::toResponse).collect(Collectors.toList());
    }

    public EventResponse approveEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
        event.setEventStatus(EventStatus.APPROVED.name());
        event.setApprovedByAdmin(CurrentUser.getId() != null ? CurrentUser.getId() : 1L);
        event.setApprovalDate(LocalDate.now());
        event.setUpdatedAt(LocalDateTime.now());
        dashboardService.logActivity("Approved event: " + event.getTitle(), CurrentUser.getEmail(), "Admin approved event");
        return eventService.toResponse(eventRepository.save(event));
    }

    public EventResponse rejectEvent(Long id, String reason) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
        event.setEventStatus(EventStatus.REJECTED.name());
        event.setApprovedByAdmin(CurrentUser.getId() != null ? CurrentUser.getId() : 1L);
        event.setApprovalDate(LocalDate.now());
        event.setRejectionReason(reason);
        event.setUpdatedAt(LocalDateTime.now());
        dashboardService.logActivity("Rejected event: " + event.getTitle(), CurrentUser.getEmail(), "Reason: " + reason);
        return eventService.toResponse(eventRepository.save(event));
    }
}
