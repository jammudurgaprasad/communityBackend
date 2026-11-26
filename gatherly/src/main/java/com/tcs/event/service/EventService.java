package com.tcs.event.service;

import com.tcs.common.Role;
import com.tcs.common.Status.EventStatus;
import com.tcs.event.dto.EventCreateRequest;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.dto.EventUpdateRequest;
import com.tcs.event.entity.Event;
import com.tcs.event.exception.EventNotFoundException;
import com.tcs.event.repository.EventRepository;
import com.tcs.eventregistration.entity.EventRegistration;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ForbiddenException;
import com.tcs.notification.service.NotificationService;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.CurrentUser;
import com.tcs.service.entity.ServiceCategory;
import com.tcs.service.repository.ServiceCategoryRepository;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final OrganizerRepository organizerRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final NotificationService notificationService;

    public EventService(EventRepository eventRepository,
                        EventRegistrationRepository registrationRepository,
                        OrganizerRepository organizerRepository,
                        OrganizationRepository organizationRepository,
                        UserRepository userRepository,
                        ServiceCategoryRepository serviceCategoryRepository,
                        NotificationService notificationService) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.organizerRepository = organizerRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.notificationService = notificationService;
    }

    public EventResponse createEvent(EventCreateRequest req) {
        Long currentUserId = CurrentUser.getId();
        if (currentUserId == null) throw new BadRequestException("User not authenticated");

        // Find organizer record (user organizer or organization)
        Optional<Organizer> organizerOpt = organizerRepository.findByUserId(currentUserId);
        if (organizerOpt.isEmpty()) {
            organizerOpt = organizerRepository.findByOrgId(currentUserId);
        }

        if (organizerOpt.isEmpty()) {
            // Check if current user role is ADMIN or has organizer rights
            String role = CurrentUser.getRole();
            if (Role.ADMIN.name().equalsIgnoreCase(role)) {
                // Admin can create on behalf or system
                Organizer adminOrg = organizerRepository.findAll().stream().findFirst()
                        .orElseGet(() -> organizerRepository.save(new Organizer(null, "USER", currentUserId, null)));
                organizerOpt = Optional.of(adminOrg);
            } else {
                throw new ForbiddenException("Only approved organizations or user organizers can list events. Please apply for organizer status first.");
            }
        }

        Organizer organizer = organizerOpt.get();

        Event event = new Event();
        event.setTitle(req.getTitle() != null ? req.getTitle().trim() : "Untitled Event");
        event.setShortDescription(req.getShortDescription() != null ? req.getShortDescription().trim() : "");
        event.setEventImage(req.getEventImage());
        event.setLocation(req.getLocation() != null ? req.getLocation().trim() : "");
        event.setStartDatetime(req.getStartDatetime() != null ? req.getStartDatetime() : LocalDateTime.now().plusDays(7));
        event.setEndDatetime(req.getEndDatetime() != null ? req.getEndDatetime() : LocalDateTime.now().plusDays(7).plusHours(3));
        event.setRegistrationDeadline(req.getRegistrationDeadline() != null ? req.getRegistrationDeadline() : LocalDateTime.now().plusDays(6));
        event.setCapacity(req.getCapacity() != null && req.getCapacity() > 0 ? req.getCapacity() : 50);
        event.setIsPaid(req.getIsPaid() != null ? req.getIsPaid() : false);
        event.setAmount(req.getAmount() != null ? req.getAmount() : java.math.BigDecimal.ZERO);
        event.setServiceId(req.getServiceId() != null ? req.getServiceId() : 1L);
        event.setOrganizerId(organizer.getId());
        event.setEventStatus(EventStatus.APPROVED.name()); // Approved by default or ready for listing
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }

    public List<EventResponse> getAllEvents(String category, String status, String search) {
        return eventRepository.findAll().stream()
                .filter(e -> {
                    if (status != null && !status.isEmpty()) {
                        return status.equalsIgnoreCase(e.getEventStatus());
                    }
                    // By default return all events that are not REJECTED (APPROVED or CANCELLED)
                    return !EventStatus.REJECTED.name().equalsIgnoreCase(e.getEventStatus());
                })
                .filter(e -> {
                    if (category != null && !category.isEmpty()) {
                        ServiceCategory sc = serviceCategoryRepository.findById(e.getServiceId()).orElse(null);
                        return sc != null && category.equalsIgnoreCase(sc.getServiceName());
                    }
                    return true;
                })
                .filter(e -> {
                    if (search != null && !search.trim().isEmpty()) {
                        String s = search.trim().toLowerCase();
                        return (e.getTitle() != null && e.getTitle().toLowerCase().contains(s)) ||
                               (e.getLocation() != null && e.getLocation().toLowerCase().contains(s)) ||
                               (e.getShortDescription() != null && e.getShortDescription().toLowerCase().contains(s));
                    }
                    return true;
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
        return toResponse(event);
    }

    public List<EventResponse> getMyEvents() {
        Long currentUserId = CurrentUser.getId();
        if (currentUserId == null) return new ArrayList<>();

        Optional<Organizer> orgOpt = organizerRepository.findByUserId(currentUserId);
        if (orgOpt.isEmpty()) {
            orgOpt = organizerRepository.findByOrgId(currentUserId);
        }

        if (orgOpt.isEmpty()) {
            return new ArrayList<>();
        }

        return eventRepository.findByOrganizerId(orgOpt.get().getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public EventResponse updateEvent(Long id, EventUpdateRequest req) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));

        if (req.getTitle() != null) event.setTitle(req.getTitle().trim());
        if (req.getShortDescription() != null) event.setShortDescription(req.getShortDescription().trim());
        if (req.getEventImage() != null) event.setEventImage(req.getEventImage());
        if (req.getLocation() != null) event.setLocation(req.getLocation().trim());
        if (req.getStartDatetime() != null) event.setStartDatetime(req.getStartDatetime());
        if (req.getEndDatetime() != null) event.setEndDatetime(req.getEndDatetime());
        if (req.getRegistrationDeadline() != null) event.setRegistrationDeadline(req.getRegistrationDeadline());
        if (req.getCapacity() != null) event.setCapacity(req.getCapacity());
        if (req.getIsPaid() != null) event.setIsPaid(req.getIsPaid());
        if (req.getAmount() != null) event.setAmount(req.getAmount());
        if (req.getServiceId() != null) event.setServiceId(req.getServiceId());
        event.setUpdatedAt(LocalDateTime.now());

        return toResponse(eventRepository.save(event));
    }

    /**
     * User Requirement:
     * When event is cancelled:
     * 1. Status is changed to CANCELLED.
     * 2. Registrations are strictly PRESERVED.
     * 3. Registered attendees receive notification.
     * 4. Users' frontends display "Event Cancelled" in their registered events.
     */
    public EventResponse cancelEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));

        event.setEventStatus(EventStatus.CANCELLED.name());
        event.setUpdatedAt(LocalDateTime.now());
        Event saved = eventRepository.save(event);

        // Notify registered users (registrations preserved!)
        List<EventRegistration> registrations = registrationRepository.findByEventId(id);
        for (EventRegistration reg : registrations) {
            notificationService.sendNotification(
                    reg.getUserId(),
                    "Event Cancelled: " + event.getTitle(),
                    "The event '" + event.getTitle() + "' has been cancelled by the organizer. Your registration history is preserved.",
                    "EVENT_CANCELLED"
            );
        }

        return toResponse(saved);
    }

    public void updateEventImageData(Long id, byte[] data, String mimeType) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
        event.setEventImageData(data);
        event.setEventImageMimeType(mimeType != null ? mimeType : "image/jpeg");
        event.setEventImage("/api/events/" + id + "/image");
        event.setUpdatedAt(LocalDateTime.now());
        eventRepository.save(event);
    }

    public Event getRaw(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
    }

    public EventResponse toResponse(Event e) {
        EventResponse r = new EventResponse();
        r.setId(e.getId());
        r.setTitle(e.getTitle());
        r.setShortDescription(e.getShortDescription());
        r.setDescription(e.getShortDescription());
        r.setEventImage(e.getEventImage() != null ? e.getEventImage() : (e.getEventImageData() != null ? "/api/events/" + e.getId() + "/image" : ""));
        r.setLocation(e.getLocation());
        r.setStartDatetime(e.getStartDatetime());
        r.setEndDatetime(e.getEndDatetime());
        r.setRegistrationDeadline(e.getRegistrationDeadline());
        r.setCapacity(e.getCapacity());
        r.setIsPaid(e.getIsPaid());
        r.setAmount(e.getAmount());
        r.setServiceId(e.getServiceId());
        r.setOrganizerId(e.getOrganizerId());
        r.setEventStatus(e.getEventStatus());
        r.setApprovedByAdmin(e.getApprovedByAdmin());
        r.setApprovalDate(e.getApprovalDate());
        r.setRejectionReason(e.getRejectionReason());
        r.setCreatedAt(e.getCreatedAt());
        r.setUpdatedAt(e.getUpdatedAt());

        // Category name
        if (e.getServiceId() != null) {
            serviceCategoryRepository.findById(e.getServiceId()).ifPresent(sc -> r.setServiceName(sc.getServiceName()));
        }

        // Organizer name
        if (e.getOrganizerId() != null) {
            organizerRepository.findById(e.getOrganizerId()).ifPresent(org -> {
                if ("ORGANIZATION".equalsIgnoreCase(org.getOrganizerType()) && org.getOrgId() != null) {
                    organizationRepository.findById(org.getOrgId()).ifPresent(o -> r.setOrganizerName(o.getOrganizationName()));
                } else if ("USER".equalsIgnoreCase(org.getOrganizerType()) && org.getUserId() != null) {
                    userRepository.findById(org.getUserId()).ifPresent(u -> r.setOrganizerName(u.getFirstName() + " " + u.getLastName()));
                }
            });
        }
        if (r.getOrganizerName() == null) r.setOrganizerName("Gatherly Organizer");

        int regCount = registrationRepository.findByEventId(e.getId()).size();
        r.setCurrentRegistrations(regCount);

        boolean open = !EventStatus.CANCELLED.name().equalsIgnoreCase(e.getEventStatus()) &&
                       (e.getRegistrationDeadline() == null || e.getRegistrationDeadline().isAfter(LocalDateTime.now())) &&
                       (e.getCapacity() == null || regCount < e.getCapacity());
        r.setRegistrationOpen(open);

        return r;
    }
}
