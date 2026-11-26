package com.tcs.eventregistration.service;

import com.tcs.common.Role;
import com.tcs.common.Status.EventStatus;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.eventregistration.dto.RegistrationResponse;
import com.tcs.eventregistration.entity.EventRegistration;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.exception.exception.ForbiddenException;
import com.tcs.exception.exception.UnauthorizedException;
import com.tcs.organizer.entity.Organizer;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final EventService eventService;
    private final UserRepository userRepository;

    public EventRegistrationService(EventRegistrationRepository registrationRepository,
                                    EventRepository eventRepository,
                                    EventService eventService,
                                    UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    public RegistrationResponse register(Long eventId) {
        Long userId = requireUser();
        Event event = eventService.find(eventId);

        if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())) {
            throw new BadRequestException("This event has been cancelled and is no longer accepting registrations");
        }
        if (!EventStatus.ACTIVE.name().equalsIgnoreCase(event.getEventStatus())
                && !EventStatus.APPROVED.name().equalsIgnoreCase(event.getEventStatus())) {
            throw new BadRequestException("This event is not open for registration");
        }
        if (event.getRegistrationDeadline() != null && java.time.LocalDate.now().isAfter(event.getRegistrationDeadline())) {
            throw new BadRequestException("Registration deadline has passed for this event");
        }

        Optional<EventRegistration> existing = registrationRepository.findByEventIdAndUserId(eventId, userId);
        long active = registrationRepository.countByEventId(eventId);
        int slots = event.getAvailableSlots() != null && event.getAvailableSlots() > 0
                ? event.getAvailableSlots()
                : (event.getCapacity() != null && event.getCapacity() > 0 ? event.getCapacity() : 0);

        if (existing.isPresent()) {
            EventRegistration registration = existing.get();
            if (!"CANCELLED".equalsIgnoreCase(registration.getRegistrationStatus())) {
                throw new ConflictException("You are already registered for this event");
            }
            if (slots > 0 && active >= slots) {
                throw new ConflictException("This event is full");
            }
            registration.setRegistrationStatus("REGISTERED");
            registration.setRegistrationDate(LocalDateTime.now());
            return toResponse(registrationRepository.save(registration));
        }

        if (slots > 0 && active >= slots) {
            throw new ConflictException("This event is full");
        }

        EventRegistration registration = new EventRegistration();
        registration.setEventId(eventId);
        registration.setUserId(userId);
        registration.setRegistrationStatus("REGISTERED");
        return toResponse(registrationRepository.save(registration));
    }

    public List<RegistrationResponse> getMyRegistrations() {
        Long userId = requireUser();
        List<RegistrationResponse> responses = new ArrayList<>();
        for (EventRegistration registration : registrationRepository.findByUserId(userId)) {
            responses.add(toResponse(registration));
        }
        return responses;
    }

    public List<RegistrationResponse> getOrganizationRegistrations() {
        String role = CurrentUser.getRole();
        List<Event> events;
        if (Role.ADMIN.equalsIgnoreCase(role)) {
            events = eventRepository.findAll();
        } else {
            Organizer organizer = eventService.currentOrganizer();
            if (organizer == null) return new ArrayList<>();
            events = eventRepository.findByOrganizerId(organizer.getId());
        }
        List<RegistrationResponse> responses = new ArrayList<>();
        for (Event event : events) {
            for (EventRegistration registration : registrationRepository.findByEventId(event.getId())) {
                responses.add(toResponse(registration));
            }
        }
        return responses;
    }

    public List<RegistrationResponse> getEventRegistrations(Long eventId) {
        Event event = eventService.find(eventId);
        if (Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole()) || eventService.isOwner(event)) {
            List<RegistrationResponse> responses = new ArrayList<>();
            for (EventRegistration registration : registrationRepository.findByEventId(eventId)) {
                responses.add(toResponse(registration));
            }
            return responses;
        }
        throw new ForbiddenException("You can only view registrations for your own events");
    }

    public void cancelMyRegistration(Long eventId) {
        Long userId = requireUser();
        EventRegistration registration = registrationRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new BadRequestException("You are not registered for this event"));
        registration.setRegistrationStatus("CANCELLED");
        registrationRepository.save(registration);
    }

    public RegistrationResponse toResponse(EventRegistration registration) {
        RegistrationResponse response = new RegistrationResponse();
        response.setId(registration.getId());
        response.setEvent_id(registration.getEventId());
        response.setUser_id(registration.getUserId());
        response.setStatus(registration.getRegistrationStatus());
        response.setRegistration_date(registration.getRegistrationDate());
        eventRepository.findById(registration.getEventId())
                .ifPresent(event -> response.setEvent(eventService.toResponse(event)));
        userRepository.findById(registration.getUserId()).ifPresent(user -> {
            response.setCitizen_name(fullName(user));
            response.setEmail_id(user.getEmailId());
            response.setPhone_number(user.getPhoneNumber());
        });
        return response;
    }

    private Long requireUser() {
        Long id = CurrentUser.getId();
        if (id == null) throw new UnauthorizedException("Please sign in to continue");
        return id;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
