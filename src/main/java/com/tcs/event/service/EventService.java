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
import com.tcs.organization.dto.OrganizationSummary;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organization.service.UserOrganizationService;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import com.tcs.volunteer.repository.VolunteerRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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
    private final NotificationService notificationService;
    private final UserOrganizationService userOrganizationService;
    private final VolunteerRepository volunteerRepository;

    public EventService(EventRepository eventRepository,
                        EventRegistrationRepository registrationRepository,
                        OrganizerRepository organizerRepository,
                        OrganizationRepository organizationRepository,
                        UserRepository userRepository,
                        NotificationService notificationService,
                        UserOrganizationService userOrganizationService,
                        VolunteerRepository volunteerRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.organizerRepository = organizerRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.userOrganizationService = userOrganizationService;
        this.volunteerRepository = volunteerRepository;
    }

    public EventResponse createEvent(EventCreateRequest req, MultipartFile image) {
        Organizer organizer = currentOrganizer();
        if (organizer == null) {
            throw new ForbiddenException("Only approved organizations or user organizers can create events");
        }

        if (Role.USER_ORGANIZER.equalsIgnoreCase(CurrentUser.getRole()) && organizer.getUserId() != null) {
            enforceUserOrganizerMonthlyLimit(organizer.getId());
        }

        Event event = new Event();
        event.setTitle(req.getTitle() != null ? req.getTitle().trim() : "Untitled Event");
        event.setDescription(req.getDescription());
        event.setFullDescription(req.getFull_description() != null ? req.getFull_description() : req.getDescription());
        event.setCategory(req.getCategory() != null ? req.getCategory() : "Community Events");

        LocalDate eventDate = req.getDate();
        validateEventDate(eventDate);
        event.setEventDate(eventDate);

        event.setStartTime(req.getStart_time() != null ? req.getStart_time() : "09:00");
        event.setEndTime(req.getEnd_time() != null ? req.getEnd_time() : "12:00");
        event.setLocation(req.getLocation());

        Integer availableSlots = req.getAvailable_slots() != null ? req.getAvailable_slots() : req.getCapacity();
        if (availableSlots == null || availableSlots <= 0) {
            throw new BadRequestException("Available slots must be greater than 0");
        }
        event.setAvailableSlots(availableSlots);
        event.setCapacity(availableSlots);

        Integer volunteerSlots = req.getVolunteer_slots();
        if (volunteerSlots != null && volunteerSlots < 0) {
            throw new BadRequestException("Volunteer slots cannot be negative");
        }
        event.setVolunteerSlots(volunteerSlots == null ? 0 : volunteerSlots);
        event.setVolunteersAllowed(req.isVolunteers_allowed() || event.getVolunteerSlots() > 0);

        LocalDate deadline = req.getRegistration_deadline();
        if (deadline != null && deadline.isAfter(eventDate)) {
            throw new BadRequestException("Registration deadline cannot be after the event date");
        }
        event.setRegistrationDeadline(deadline);

        String pincode = req.getPincode() != null ? req.getPincode().trim() : "";
        if (pincode.isEmpty()) {
            throw new BadRequestException("Pincode is required");
        }
        event.setPincode(pincode);

        event.setRegistrationInformation(req.getRegistration_information());
        event.setOrganizerId(organizer.getId());
        // Every newly listed event must be reviewed by an admin before it appears.
        event.setEventStatus(EventStatus.PENDING.name());

        if (image != null && !image.isEmpty()) {
            if (image.getSize() > 5L * 1024 * 1024) throw new BadRequestException("Event image must be 5 MB or smaller");
            try {
                event.setImageData(image.getBytes());
                event.setImageMimeType(image.getContentType());
            } catch (IOException e) {
                throw new BadRequestException("Could not read the uploaded event image");
            }
        }

        Event saved = eventRepository.save(event);
        for (com.tcs.user.entity.User user : userRepository.findAll()) {
            if (com.tcs.common.Role.ADMIN.equalsIgnoreCase(user.getRole())) {
                notificationService.sendNotification(user.getId(), "New event listed",
                        "A new event '" + saved.getTitle() + "' was listed and is awaiting review.",
                        "EVENT_LISTED", "/events/" + saved.getId());
            }
        }
        return toResponse(saved);
    }

    private void validateEventDate(LocalDate eventDate) {
        if (eventDate == null) throw new BadRequestException("Event date is required");
        LocalDate today = LocalDate.now();
        if (eventDate.isBefore(today)) {
            throw new BadRequestException("Event date cannot be in the past");
        }
        if (eventDate.isAfter(today.plusDays(30))) {
            throw new BadRequestException("Event date can be selected only within the next 30 days");
        }
    }

    private void enforceUserOrganizerMonthlyLimit(Long organizerId) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
        long count = 0;
        for (Event event : eventRepository.findByOrganizerId(organizerId)) {
            LocalDate created = event.getCreatedAt() != null ? event.getCreatedAt().toLocalDate() : null;
            if (created != null && !created.isBefore(monthStart) && !created.isAfter(monthEnd)
                    && !EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())
                    && !EventStatus.REJECTED.name().equalsIgnoreCase(event.getEventStatus())) {
                count++;
            }
        }
        if (count >= 20) {
            throw new BadRequestException("You can list up to 20 events per month");
        }
    }

    public List<EventResponse> getAllEvents(String category, String search, String pincode) {
        final String preferredPincode = pincode != null ? pincode.trim() : "";
        return eventRepository.findAll().stream()
                .filter(e -> EventStatus.ACTIVE.name().equalsIgnoreCase(e.getEventStatus())
                        || EventStatus.APPROVED.name().equalsIgnoreCase(e.getEventStatus()))
                .filter(e -> category == null || category.isBlank() || category.equalsIgnoreCase(e.getCategory()))
                .filter(e -> {
                    if (search == null || search.isBlank()) return true;
                    String term = search.trim().toLowerCase();
                    return contains(e.getTitle(), term) || contains(e.getLocation(), term)
                            || contains(e.getDescription(), term) || contains(e.getCategory(), term)
                            || contains(e.getPincode(), term);
                })
                .sorted((a, b) -> {
                    int pinCmp = Boolean.compare(matchesPincode(b, preferredPincode), matchesPincode(a, preferredPincode));
                    if (pinCmp != 0) return pinCmp;
                    LocalDateTime ca = a.getCreatedAt();
                    LocalDateTime cb = b.getCreatedAt();
                    if (ca == null && cb == null) return Long.compare(nullSafeId(b), nullSafeId(a));
                    if (ca == null) return 1;
                    if (cb == null) return -1;
                    int createdCmp = cb.compareTo(ca);
                    if (createdCmp != 0) return createdCmp;
                    return Long.compare(nullSafeId(b), nullSafeId(a));
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private boolean matchesPincode(Event event, String preferredPincode) {
        return !preferredPincode.isEmpty() && event.getPincode() != null
                && preferredPincode.equalsIgnoreCase(event.getPincode().trim());
    }

    private long nullSafeId(Event event) {
        return event.getId() != null ? event.getId() : 0L;
    }

    private boolean isRegistrationOpenForListing(Event event) {
        if (event == null) return false;
        if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.REJECTED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.PENDING.name().equalsIgnoreCase(event.getEventStatus())) {
            return false;
        }
        if (event.getRegistrationDeadline() != null && LocalDate.now().isAfter(event.getRegistrationDeadline())) {
            return false;
        }
        int slots = effectiveAvailableSlots(event);
        if (slots <= 0) return true;
        long registrations = registrationRepository.countByEventId(event.getId());
        return registrations < slots;
    }

    public List<EventResponse> getAllEventsForAdmin() {
        return eventRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public EventResponse getEventById(Long id) {
        return toResponse(find(id));
    }

    public Event find(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found with id: " + id));
    }

    public List<EventResponse> getMyEvents() {
        String role = CurrentUser.getRole();
        if (Role.ADMIN.equalsIgnoreCase(role)) {
            return getAllEventsForAdmin();
        }
        Organizer organizer = currentOrganizer();
        if (organizer == null) return new ArrayList<>();
        return eventRepository.findByOrganizerId(organizer.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public EventResponse updateEvent(Long id, EventUpdateRequest req) {
        Event event = find(id);
        assertCanManage(event);

        if (req.getTitle() != null) event.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) event.setDescription(req.getDescription());
        if (req.getFull_description() != null) event.setFullDescription(req.getFull_description());
        if (req.getCategory() != null) event.setCategory(req.getCategory());
        if (req.getDate() != null) {
            validateEventDate(req.getDate());
            event.setEventDate(req.getDate());
        }
        if (req.getStart_time() != null) event.setStartTime(req.getStart_time());
        if (req.getEnd_time() != null) event.setEndTime(req.getEnd_time());
        if (req.getLocation() != null) event.setLocation(req.getLocation());
        if (req.getAvailable_slots() != null) {
            if (req.getAvailable_slots() <= 0) throw new BadRequestException("Available slots must be greater than 0");
            event.setAvailableSlots(req.getAvailable_slots());
            event.setCapacity(req.getAvailable_slots());
        } else if (req.getCapacity() != null) {
            if (req.getCapacity() <= 0) throw new BadRequestException("Available slots must be greater than 0");
            event.setCapacity(req.getCapacity());
            event.setAvailableSlots(req.getCapacity());
        }
        if (req.getVolunteer_slots() != null) {
            if (req.getVolunteer_slots() < 0) throw new BadRequestException("Volunteer slots cannot be negative");
            event.setVolunteerSlots(req.getVolunteer_slots());
            event.setVolunteersAllowed(req.getVolunteer_slots() > 0 || Boolean.TRUE.equals(req.getVolunteers_allowed()));
        }
        if (req.getRegistration_deadline() != null) {
            if (event.getEventDate() != null && req.getRegistration_deadline().isAfter(event.getEventDate())) {
                throw new BadRequestException("Registration deadline cannot be after the event date");
            }
            event.setRegistrationDeadline(req.getRegistration_deadline());
        }
        if (req.getPincode() != null) event.setPincode(req.getPincode().trim());
        if (req.getRegistration_information() != null) event.setRegistrationInformation(req.getRegistration_information());
        if (req.getVolunteers_allowed() != null) event.setVolunteersAllowed(req.getVolunteers_allowed());

        return toResponse(eventRepository.save(event));
    }

    /**
     * Cancelling an event preserves every registration; only the event status
     * changes. Registered citizens therefore still see it, marked as cancelled.
     */
    public EventResponse cancelEvent(Long id) {
        Event event = find(id);
        assertCanManage(event);

        event.setEventStatus(EventStatus.CANCELLED.name());
        Event saved = eventRepository.save(event);

        for (EventRegistration registration : registrationRepository.findByEventId(id)) {
            notificationService.sendNotification(
                    registration.getUserId(),
                    "Event cancelled: " + event.getTitle(),
                    "The event '" + event.getTitle() + "' has been cancelled. Your registration history has been preserved.",
                    "EVENT_CANCELLED", "/events/" + event.getId());
        }
        return toResponse(saved);
    }

    public EventResponse uploadImage(Long id, MultipartFile file) {
        Event event = find(id);
        assertCanManage(event);
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new BadRequestException("Event image must be 5 MB or smaller");
        }
        try {
            event.setImageData(file.getBytes());
            event.setImageMimeType(file.getContentType());
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded event image");
        }
        return toResponse(eventRepository.save(event));
    }

    public byte[] getImageData(Long id) {
        return find(id).getImageData();
    }

    public String getImageMimeType(Long id) {
        return find(id).getImageMimeType();
    }

    public boolean isOwner(Event event) {
        Organizer organizer = currentOrganizer();
        return organizer != null && organizer.getId().equals(event.getOrganizerId());
    }

    public void assertCanManage(Event event) {
        if (Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole())) return;
        if (!isOwner(event)) {
            throw new ForbiddenException("You can only manage events that belong to you");
        }
    }

    public Organizer currentOrganizer() {
        Long id = CurrentUser.getId();
        String role = CurrentUser.getRole();
        if (id == null || role == null) return null;
        if (Role.ORGANIZATION.equalsIgnoreCase(role)) {
            Optional<Organizer> organizer = organizerRepository.findByOrgId(id);
            if (organizer.isPresent()) return organizer.get();
            Organization organization = organizationRepository.findById(id).orElse(null);
            if (organization == null) return null;
            Organizer created = new Organizer();
            created.setOrganizerType("ORGANIZATION");
            created.setOrgId(id);
            return organizerRepository.save(created);
        }
        if (Role.USER_ORGANIZER.equalsIgnoreCase(role) || Role.ADMIN.equalsIgnoreCase(role)) {
            return organizerRepository.findByUserId(id).orElse(null);
        }
        return null;
    }

    public EventResponse toResponse(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setFull_description(event.getFullDescription());
        response.setCategory(event.getCategory());
        response.setDate(event.getEventDate());
        response.setStart_time(event.getStartTime());
        response.setEnd_time(event.getEndTime());
        response.setLocation(event.getLocation());
        response.setCapacity(event.getCapacity());
        response.setAvailable_slots(effectiveAvailableSlots(event));
        response.setVolunteer_slots(effectiveVolunteerSlots(event));
        response.setRegistration_deadline(event.getRegistrationDeadline());
        response.setPincode(event.getPincode());
        response.setRegistration_information(event.getRegistrationInformation());
        response.setVolunteers_allowed(event.isVolunteersAllowed());
        response.setEvent_status(event.getEventStatus());
        response.setOrganizer_id(event.getOrganizerId());
        response.setCreated_at(event.getCreatedAt());
        response.setUpdated_at(event.getUpdatedAt());
        if (event.getImageData() != null && event.getImageData().length > 0) {
            response.setImage_url("/api/events/" + event.getId() + "/image");
        }

        int registrations = registrationRepository.findByEventId(event.getId()).size();
        response.setCurrent_registrations(registrations);
        int volunteerCount = countActiveVolunteers(event.getId());
        response.setCurrent_volunteers(volunteerCount);
        response.setRegistration_open(isRegistrationOpen(event, registrations));
        response.setVolunteer_open(isVolunteerOpen(event, volunteerCount));

        response.setOrganization(resolveOrganization(event.getOrganizerId()));
        return response;
    }

    private int effectiveAvailableSlots(Event event) {
        if (event.getAvailableSlots() != null && event.getAvailableSlots() > 0) return event.getAvailableSlots();
        if (event.getCapacity() != null && event.getCapacity() > 0) return event.getCapacity();
        return 0;
    }

    private int effectiveVolunteerSlots(Event event) {
        if (event.getVolunteerSlots() != null && event.getVolunteerSlots() >= 0) return event.getVolunteerSlots();
        return event.isVolunteersAllowed() ? 0 : 0;
    }

    private int countActiveVolunteers(Long eventId) {
        if (eventId == null) return 0;
        int count = 0;
        for (com.tcs.volunteer.entity.Volunteer v : volunteerRepository.findByEventId(eventId)) {
            String status = v.getVolunteerStatus();
            if (status == null || (!"REJECTED".equalsIgnoreCase(status) && !"WITHDRAWN".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status))) {
                count++;
            }
        }
        return count;
    }

    private boolean isRegistrationOpen(Event event, int registrations) {
        if (event == null) return false;
        if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.REJECTED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.PENDING.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.COMPLETED.name().equalsIgnoreCase(event.getEventStatus())) {
            return false;
        }
        if (event.getRegistrationDeadline() != null && LocalDate.now().isAfter(event.getRegistrationDeadline())) {
            return false;
        }
        int slots = effectiveAvailableSlots(event);
        return slots <= 0 || registrations < slots;
    }

    private boolean isVolunteerOpen(Event event, int volunteerCount) {
        if (event == null || !event.isVolunteersAllowed()) return false;
        if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.REJECTED.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.PENDING.name().equalsIgnoreCase(event.getEventStatus())
                || EventStatus.COMPLETED.name().equalsIgnoreCase(event.getEventStatus())) {
            return false;
        }
        if (event.getRegistrationDeadline() != null && LocalDate.now().isAfter(event.getRegistrationDeadline())) {
            return false;
        }
        int slots = effectiveVolunteerSlots(event);
        return slots <= 0 || volunteerCount < slots;
    }

    public OrganizationSummary resolveOrganization(Long organizerId) {
        OrganizationSummary summary = new OrganizationSummary();
        if (organizerId != null) {
            Optional<Organizer> organizer = organizerRepository.findById(organizerId);
            if (organizer.isPresent()) {
                Organizer owner = organizer.get();
                if (owner.getOrgId() != null) {
                    Optional<Organization> organization = organizationRepository.findById(owner.getOrgId());
                    if (organization.isPresent()) {
                        return toSummary(organization.get());
                    }
                } else if (owner.getUserId() != null) {
                    Optional<User> user = userRepository.findById(owner.getUserId());
                    if (user.isPresent()) {
                        User u = user.get();
                        summary.setId(0L);
                        summary.setOrganization_name(fullName(u));
                        summary.setOrganization_address(u.getAddress());
                        summary.setEmail_id(u.getEmailId());
                        summary.setPhone_no(u.getPhoneNumber());
                        summary.setVerification_status("VERIFIED");
                        summary.setOrganization_type("User Organizer");
                        summary.setDescription(u.getBio());
                        if (u.getProfilePicData() != null && u.getProfilePicData().length > 0) {
                            summary.setProfile_pic("/api/users/" + u.getId() + "/profile-pic");
                        }
                        return summary;
                    }
                }
            }
        }
        summary.setId(0L);
        summary.setOrganization_name("Gatherly Organizer");
        summary.setOrganization_type("Community");
        summary.setVerification_status("VERIFIED");
        return summary;
    }

    public OrganizationSummary toSummary(Organization organization) {
        OrganizationSummary summary = new OrganizationSummary();
        summary.setId(organization.getId());
        summary.setOrganization_name(organization.getOrganizationName());
        summary.setOrganization_address(organization.getOrganizationAddress());
        summary.setState(organization.getState());
        summary.setPincode(organization.getPincode());
        summary.setWebsite_url(organization.getWebsiteUrl());
        summary.setEmail_id(organization.getEmailId());
        summary.setPhone_no(organization.getPhoneNo());
        summary.setVerification_status(organization.getVerificationStatus());
        summary.setVerification_date(organization.getVerificationDate());
        summary.setDescription(organization.getDescription());
        summary.setOrganization_type(organization.getOrganizationType());
        if (organization.getProfilePicData() != null && organization.getProfilePicData().length > 0) {
            summary.setProfile_pic("/api/organizations/" + organization.getId() + "/profile-pic");
        }
        if (organization.getVerifiedByAdmin() != null) {
            userRepository.findById(organization.getVerifiedByAdmin())
                    .ifPresent(admin -> summary.setVerified_by_admin(fullName(admin)));
        }
        return summary;
    }

    private boolean contains(String value, String term) {
        return value != null && value.toLowerCase().contains(term);
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
