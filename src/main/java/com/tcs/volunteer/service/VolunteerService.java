package com.tcs.volunteer.service;

import com.tcs.common.Role;
import com.tcs.event.entity.Event;
import com.tcs.event.service.EventService;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.exception.exception.ForbiddenException;
import com.tcs.exception.exception.UnauthorizedException;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import com.tcs.volunteer.dto.VolunteerResponse;
import com.tcs.volunteer.entity.Volunteer;
import com.tcs.volunteer.repository.VolunteerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final EventService eventService;
    private final UserRepository userRepository;

    public VolunteerService(VolunteerRepository volunteerRepository,
                            EventService eventService,
                            UserRepository userRepository) {
        this.volunteerRepository = volunteerRepository;
        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    public VolunteerResponse applyToVolunteer(Long eventId) {
        return applyToVolunteer(eventId, null);
    }

    public VolunteerResponse applyToVolunteer(Long eventId, String message) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new UnauthorizedException("Please sign in to volunteer");
        Event event = eventService.find(eventId);
        if (!event.isVolunteersAllowed()) {
            throw new BadRequestException("This event is not accepting volunteers");
        }
        if (!com.tcs.common.Status.EventStatus.ACTIVE.name().equalsIgnoreCase(event.getEventStatus())
                && !com.tcs.common.Status.EventStatus.APPROVED.name().equalsIgnoreCase(event.getEventStatus())) {
            throw new BadRequestException("This event is not open for volunteering");
        }
        if (event.getRegistrationDeadline() != null && java.time.LocalDate.now().isAfter(event.getRegistrationDeadline())) {
            throw new BadRequestException("Registration deadline has passed for this event");
        }

        int slots = event.getVolunteerSlots() != null ? event.getVolunteerSlots() : 0;
        long activeVolunteers = volunteerRepository.findByEventId(eventId).stream()
                .filter(v -> v.getVolunteerStatus() != null
                        && !"REJECTED".equalsIgnoreCase(v.getVolunteerStatus())
                        && !"WITHDRAWN".equalsIgnoreCase(v.getVolunteerStatus())
                        && !"CANCELLED".equalsIgnoreCase(v.getVolunteerStatus()))
                .count();

        Optional<Volunteer> existing = volunteerRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent()) {
            Volunteer current = existing.get();
            String st = current.getVolunteerStatus() == null ? "" : current.getVolunteerStatus().toUpperCase();
            if ("CONFIRMED".equals(st) || "ACCEPTED".equals(st) || "PENDING".equals(st)) {
                throw new ConflictException("You have already volunteered for this event");
            }
            if (slots > 0 && activeVolunteers >= slots) {
                throw new ConflictException("Volunteer slots are full for this event");
            }
            current.setMessage(message);
            current.setVolunteerStatus("CONFIRMED");
            return toResponse(volunteerRepository.save(current));
        }

        if (slots > 0 && activeVolunteers >= slots) {
            throw new ConflictException("Volunteer slots are full for this event");
        }

        Volunteer volunteer = new Volunteer();
        volunteer.setEventId(eventId);
        volunteer.setUserId(userId);
        volunteer.setMessage(message);
        volunteer.setVolunteerStatus("CONFIRMED");
        return toResponse(volunteerRepository.save(volunteer));
    }

    public List<VolunteerResponse> getMyVolunteering() {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new UnauthorizedException("Please sign in to continue");
        return volunteerRepository.findByUserId(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<VolunteerResponse> getUserVolunteering(Long userId) {
        return volunteerRepository.findByUserId(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<VolunteerResponse> getEventVolunteers(Long eventId) {
        Event event = eventService.find(eventId);
        if (!Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole()) && !eventService.isOwner(event)) {
            throw new ForbiddenException("You can only view volunteers for your own events");
        }
        return volunteerRepository.findByEventId(eventId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public VolunteerResponse updateStatus(Long id, String status) {
        Volunteer volunteer = volunteerRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Volunteer application not found"));
        Event event = eventService.find(volunteer.getEventId());
        if (!Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole()) && !eventService.isOwner(event)) {
            throw new ForbiddenException("You can only manage volunteers for your own events");
        }
        if (status == null || status.isBlank()) throw new BadRequestException("A status is required");
        volunteer.setVolunteerStatus(status.toUpperCase());
        return toResponse(volunteerRepository.save(volunteer));
    }

    public VolunteerResponse toResponse(Volunteer volunteer) {
        VolunteerResponse response = new VolunteerResponse();
        response.setId(volunteer.getId());
        response.setEvent_id(volunteer.getEventId());
        response.setUser_id(volunteer.getUserId());
        response.setMessage(volunteer.getMessage());
        response.setStatus(volunteer.getVolunteerStatus());
        response.setApplication_date(volunteer.getApplicationDate());

        userRepository.findById(volunteer.getUserId()).ifPresent(user -> {
            response.setUser_name(fullName(user));
            response.setUser_email(user.getEmailId());
        });
        response.setEvent(eventService.toResponse(eventService.find(volunteer.getEventId())));
        return response;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
