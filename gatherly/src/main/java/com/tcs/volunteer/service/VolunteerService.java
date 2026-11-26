package com.tcs.volunteer.service;

import com.tcs.common.Status.VolunteerStatus;
import com.tcs.event.dto.EventResponse;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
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
    private final EventRepository eventRepository;
    private final EventService eventService;
    private final UserRepository userRepository;

    public VolunteerService(VolunteerRepository volunteerRepository,
                            EventRepository eventRepository,
                            EventService eventService,
                            UserRepository userRepository) {
        this.volunteerRepository = volunteerRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    public VolunteerResponse applyToVolunteer(Long eventId) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new BadRequestException("User must be logged in to volunteer");

        Optional<Volunteer> existing = volunteerRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent()) {
            throw new ConflictException("You have already applied to volunteer for this event");
        }

        Volunteer v = new Volunteer(null, eventId, userId);
        Volunteer saved = volunteerRepository.save(v);
        return toResponse(saved);
    }

    public List<VolunteerResponse> getUserVolunteering(Long userId) {
        return volunteerRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<VolunteerResponse> getEventVolunteers(Long eventId) {
        return volunteerRepository.findByEventId(eventId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public VolunteerResponse toResponse(Volunteer v) {
        VolunteerResponse r = new VolunteerResponse();
        r.setId(v.getId());
        r.setEventId(v.getEventId());
        r.setUserId(v.getUserId());
        r.setApplicationDate(v.getApplicationDate());
        r.setVolunteerStatus(v.getVolunteerStatus());

        User u = userRepository.findById(v.getUserId()).orElse(null);
        if (u != null) {
            r.setUserName(u.getFirstName() + " " + u.getLastName());
            r.setUserEmail(u.getEmailId());
        }

        Event e = eventRepository.findById(v.getEventId()).orElse(null);
        if (e != null) {
            r.setEvent(eventService.toResponse(e));
        }
        return r;
    }
}
