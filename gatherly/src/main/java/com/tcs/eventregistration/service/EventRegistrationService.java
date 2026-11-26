package com.tcs.eventregistration.service;

import com.tcs.common.Status.AttendanceStatus;
import com.tcs.common.Status.EventStatus;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.entity.Event;
import com.tcs.event.exception.EventNotFoundException;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.eventregistration.dto.RegistrationResponse;
import com.tcs.eventregistration.entity.EventRegistration;
import com.tcs.eventregistration.exception.RegistrationNotFoundException;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.notification.service.NotificationService;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final EventService eventService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public EventRegistrationService(EventRegistrationRepository registrationRepository,
                                   EventRepository eventRepository,
                                   EventService eventService,
                                   UserRepository userRepository,
                                   NotificationService notificationService) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public RegistrationResponse registerForEvent(Long eventId) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new BadRequestException("User must be authenticated to register");

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + eventId));

        if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())) {
            throw new BadRequestException("Cannot register for a cancelled event");
        }

        if (event.getRegistrationDeadline() != null && event.getRegistrationDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Registration deadline has passed for this event");
        }

        int currentCount = registrationRepository.findByEventId(eventId).size();
        if (event.getCapacity() != null && currentCount >= event.getCapacity()) {
            throw new BadRequestException("Event is at maximum capacity");
        }

        Optional<EventRegistration> existing = registrationRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent()) {
            EventRegistration reg = existing.get();
            if (AttendanceStatus.CANCELLED.name().equalsIgnoreCase(reg.getAttendanceStatus())) {
                reg.setAttendanceStatus(AttendanceStatus.REGISTERED.name());
                reg.setRegistrationDate(LocalDateTime.now());
                registrationRepository.save(reg);
                return toResponse(reg);
            }
            throw new ConflictException("You are already registered for this event");
        }

        EventRegistration reg = new EventRegistration(null, eventId, userId);
        EventRegistration saved = registrationRepository.save(reg);

        notificationService.sendNotification(
                userId,
                "Registration Confirmed: " + event.getTitle(),
                "You have successfully registered for '" + event.getTitle() + "'. We look forward to seeing you there!",
                "REGISTRATION_CONFIRMED"
        );

        return toResponse(saved);
    }

    public List<RegistrationResponse> getUserRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<RegistrationResponse> getEventParticipants(Long eventId) {
        return registrationRepository.findByEventId(eventId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void cancelRegistration(Long registrationId) {
        Long userId = CurrentUser.getId();
        EventRegistration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException("Registration not found with id: " + registrationId));

        if (!reg.getUserId().equals(userId) && !"ADMIN".equalsIgnoreCase(CurrentUser.getRole())) {
            throw new BadRequestException("Not authorized to cancel this registration");
        }

        reg.setAttendanceStatus(AttendanceStatus.CANCELLED.name());
        registrationRepository.save(reg);
    }

    public RegistrationResponse toResponse(EventRegistration reg) {
        RegistrationResponse r = new RegistrationResponse();
        r.setId(reg.getId());
        r.setEventId(reg.getEventId());
        r.setUserId(reg.getUserId());
        r.setRegistrationDate(reg.getRegistrationDate());
        r.setAttendanceStatus(reg.getAttendanceStatus());

        User u = userRepository.findById(reg.getUserId()).orElse(null);
        if (u != null) {
            r.setUserName(u.getFirstName() + " " + u.getLastName());
            r.setUserEmail(u.getEmailId());
            r.setUserPhone(u.getPhoneNumber());
        }

        Event e = eventRepository.findById(reg.getEventId()).orElse(null);
        if (e != null) {
            EventResponse eventResp = eventService.toResponse(e);
            r.setEvent(eventResp);
            // If the event itself is CANCELLED, attendance status reflects it
            if (EventStatus.CANCELLED.name().equalsIgnoreCase(e.getEventStatus())) {
                r.setAttendanceStatus(AttendanceStatus.CANCELLED.name());
            }
        }
        return r;
    }
}
