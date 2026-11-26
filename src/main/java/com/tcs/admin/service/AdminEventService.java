package com.tcs.admin.service;

import com.tcs.admin.entity.ActivityLog;
import com.tcs.admin.repository.ActivityLogRepository;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.entity.Event;
import com.tcs.event.exception.EventNotFoundException;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminEventService {

    private final EventRepository eventRepository;
    private final EventService eventService;
    private final ActivityLogRepository activityLogRepository;

    public AdminEventService(EventRepository eventRepository, EventService eventService,
                             ActivityLogRepository activityLogRepository) {
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.activityLogRepository = activityLogRepository;
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream().map(eventService::toResponse).collect(Collectors.toList());
    }

    public EventResponse approveEvent(Long id) {
        Event event = find(id);
        event.setEventStatus("ACTIVE");
        log("Approved event: " + event.getTitle());
        return eventService.toResponse(eventRepository.save(event));
    }

    public EventResponse rejectEvent(Long id, String reason) {
        Event event = find(id);
        event.setEventStatus("REJECTED");
        log("Rejected event: " + event.getTitle() + (reason != null ? " (" + reason + ")" : ""));
        return eventService.toResponse(eventRepository.save(event));
    }

    private Event find(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
    }

    private void log(String action) {
        activityLogRepository.save(new ActivityLog(action,
                CurrentUser.getEmail() != null ? CurrentUser.getEmail() : "Administrator", "Event moderation"));
    }
}
