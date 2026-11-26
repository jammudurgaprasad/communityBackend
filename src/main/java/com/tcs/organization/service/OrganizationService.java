package com.tcs.organization.service;

import com.tcs.common.Role;
import com.tcs.common.Status.EventStatus;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.eventregistration.entity.EventRegistration;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.notification.service.NotificationService;
import com.tcs.organization.dto.OrganizationRegisterRequest;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.dto.OrganizationUpdateRequest;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.exception.OrganizationNotFoundException;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizer.entity.Organizer;
import com.tcs.user.dto.ChangePasswordRequest;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.CurrentUser;
import com.tcs.security.PasswordUtil;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizerRepository organizerRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventRegistrationRepository registrationRepository;
    private final NotificationService notificationService;

    public OrganizationService(OrganizationRepository organizationRepository,
                               OrganizerRepository organizerRepository,
                               EventRepository eventRepository,
                               UserRepository userRepository,
                               EventRegistrationRepository registrationRepository,
                               NotificationService notificationService) {
        this.organizationRepository = organizationRepository;
        this.organizerRepository = organizerRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
        this.notificationService = notificationService;
    }

    public OrganizationResponse registerOrganization(OrganizationRegisterRequest req,
                                                     MultipartFile profilePic,
                                                     MultipartFile supportingDoc) {
        if (req.getEmail_id() == null || req.getEmail_id().isBlank()) {
            throw new BadRequestException("Organization email address is required");
        }
        if (organizationRepository.findByEmailId(req.getEmail_id()).isPresent()) {
            throw new ConflictException("An organization with this email address already exists");
        }
        String normalizedEmail = req.getEmail_id().trim().toLowerCase();
        userRepository.findByEmailId(normalizedEmail).ifPresent(user -> {
            boolean alreadyOwnsOrganization = organizationRepository.findByUserId(user.getId()).isPresent()
                    || organizerRepository.findByUserId(user.getId()).isPresent()
                    || Role.USER_ORGANIZER.equalsIgnoreCase(user.getRole());
            if (alreadyOwnsOrganization) {
                throw new ConflictException("This user already owns an organization and cannot register another one");
            }
        });
        if (req.getPassword() == null || req.getPassword().length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters long");
        }

        Organization org = new Organization();
        org.setOrganizationName(req.getOrganization_name());
        org.setRegistrationNumber(req.getRegistration_number());
        org.setStartDate(req.getStart_date());
        org.setOrganizationAddress(req.getOrganization_address());
        org.setState(req.getState());
        org.setPincode(req.getPincode());
        org.setWebsiteUrl(req.getWebsite_url());
        org.setEmailId(req.getEmail_id().trim().toLowerCase());
        org.setPhoneNo(req.getPhone_no());
        org.setPassword(PasswordUtil.hashPassword(req.getPassword()));
        org.setDescription(req.getDescription());
        org.setOrganizationType(req.getOrganization_type() != null ? req.getOrganization_type() : "NGO");
        org.setVerificationStatus("PENDING");

        applyProfilePic(org, profilePic);
        applySupportingDoc(org, supportingDoc);

        org = organizationRepository.save(org);

        // Every organization gets an organizer identity so it can own events.
        Organizer organizer = new Organizer();
        organizer.setOrganizerType("ORGANIZATION");
        organizer.setOrgId(org.getId());
        organizerRepository.save(organizer);

        for (com.tcs.user.entity.User user : userRepository.findAll()) {
            if (com.tcs.common.Role.ADMIN.equalsIgnoreCase(user.getRole())) {
                notificationService.sendNotification(user.getId(), "Organization registration",
                        "A new organization '" + org.getOrganizationName() + "' registered and is awaiting verification.",
                        "ORG_REGISTRATION", "/admin/organization-verification");
            }
        }

        return toResponse(org);
    }

    public OrganizationResponse getOrganizationById(Long id) {
        return toResponse(find(id));
    }

    public OrganizationResponse getMyOrganization() {
        Long id = CurrentUser.getId();
        if (id == null) {
            throw new OrganizationNotFoundException("Organization is not signed in");
        }
        if (Role.USER_ORGANIZER.equalsIgnoreCase(CurrentUser.getRole())) {
            Organization userOrganization = organizationRepository.findByUserId(id)
                    .orElseThrow(() -> new OrganizationNotFoundException(
                            "List an event to create your user organization first"));
            return toResponse(userOrganization);
        }
        return toResponse(find(id));
    }

    public List<OrganizationResponse> getAllOrganizations(String status) {
        List<Organization> organizations = (status == null || status.isBlank())
                ? organizationRepository.findAll()
                : organizationRepository.findAllByStatus(status.toUpperCase());
        return organizations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<OrganizationResponse> getVerifiedOrganizations() {
        return organizationRepository.findAllByStatus("VERIFIED").stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public OrganizationResponse updateOrganization(Long id, OrganizationUpdateRequest req) {
        Organization org = find(id);
        if (req.getOrganization_name() != null) org.setOrganizationName(req.getOrganization_name());
        if (req.getOrganization_address() != null) org.setOrganizationAddress(req.getOrganization_address());
        if (req.getState() != null) org.setState(req.getState());
        if (req.getPincode() != null) org.setPincode(req.getPincode());
        if (req.getWebsite_url() != null) org.setWebsiteUrl(req.getWebsite_url());
        if (req.getPhone_no() != null) org.setPhoneNo(req.getPhone_no());
        if (req.getDescription() != null) org.setDescription(req.getDescription());
        if (req.getOrganization_type() != null) org.setOrganizationType(req.getOrganization_type());
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);
        return toResponse(org);
    }

    public OrganizationResponse uploadSupportingDoc(Long id, MultipartFile file) {
        Organization org = find(id);
        applySupportingDoc(org, file);
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);
        return toResponse(org);
    }

    public OrganizationResponse uploadProfilePic(Long id, MultipartFile file) {
        Organization org = find(id);
        applyProfilePic(org, file);
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);
        return toResponse(org);
    }

    public void changePassword(Long id, ChangePasswordRequest req) {
        Organization org = find(id);
        if (!PasswordUtil.checkPassword(req.getOld_password(), org.getPassword())) {
            throw new BadRequestException("The current password is incorrect");
        }
        if (req.getNew_password() == null || req.getNew_password().length() < 8) {
            throw new BadRequestException("The new password must be at least 8 characters long");
        }
        org.setPassword(PasswordUtil.hashPassword(req.getNew_password()));
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);
    }

    public byte[] getSupportingDocData(Long id) {
        return find(id).getSupportingDocData();
    }

    public String getSupportingDocMimeType(Long id) {
        return find(id).getSupportingDocMimeType();
    }

    public String getSupportingDocName(Long id) {
        return find(id).getSupportingDocName();
    }

    public byte[] getProfilePicData(Long id) {
        return find(id).getProfilePicData();
    }

    public String getProfilePicMimeType(Long id) {
        return find(id).getProfilePicMimeType();
    }

    /**
     * Deleting an organization cancels every event it owns. Registrations are
     * preserved so citizens still see the event marked as cancelled.
     */
    public void deleteOrganization(Long id) {
        find(id);
        Optional<Organizer> organizer = organizerRepository.findByOrgId(id);
        organizer.ifPresent(o -> {
            for (Event event : eventRepository.findByOrganizerId(o.getId())) {
                if (EventStatus.CANCELLED.name().equalsIgnoreCase(event.getEventStatus())) continue;
                boolean upcoming = event.getEventDate() == null || !event.getEventDate().isBefore(java.time.LocalDate.now());
                if (!upcoming) continue;
                event.setEventStatus(EventStatus.CANCELLED.name());
                event.setUpdatedAt(LocalDateTime.now());
                eventRepository.save(event);
                for (EventRegistration registration : registrationRepository.findByEventId(event.getId())) {
                    if (registration.getUserId() != null) {
                        notificationService.sendNotification(
                                registration.getUserId(),
                                "Event cancelled",
                                "The event '" + event.getTitle() + "' was cancelled because the organization was removed by an administrator.",
                                "EVENT_CANCELLED",
                                "/events/" + event.getId()
                        );
                    }
                }
            }
            organizerRepository.deleteById(o.getId());
        });
        organizationRepository.deleteById(id);
    }

    public Organization find(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));
    }

    private void applyProfilePic(Organization org, MultipartFile file) {
        if (file == null || file.isEmpty()) return;
        if (file.getSize() > 5L * 1024 * 1024) throw new BadRequestException("Profile picture must be 5 MB or smaller");
        try {
            org.setProfilePicData(file.getBytes());
            org.setProfilePicMimeType(file.getContentType());
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded profile picture");
        }
    }

    private void applySupportingDoc(Organization org, MultipartFile file) {
        if (file == null || file.isEmpty()) return;
        if (file.getSize() > 5L * 1024 * 1024) throw new BadRequestException("Supporting document must be 5 MB or smaller");
        try {
            org.setSupportingDocData(file.getBytes());
            org.setSupportingDocMimeType(file.getContentType());
            org.setSupportingDocName(file.getOriginalFilename());
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded supporting document");
        }
    }

    public OrganizationResponse toResponse(Organization org) {
        OrganizationResponse resp = new OrganizationResponse();
        resp.setId(org.getId());
        resp.setOrganization_name(org.getOrganizationName());
        resp.setRegistration_number(org.getRegistrationNumber());
        resp.setStart_date(org.getStartDate());
        resp.setOrganization_address(org.getOrganizationAddress());
        resp.setState(org.getState());
        resp.setPincode(org.getPincode());
        resp.setWebsite_url(org.getWebsiteUrl());
        resp.setEmail_id(org.getEmailId());
        resp.setPhone_no(org.getPhoneNo());
        resp.setDescription(org.getDescription());
        resp.setOrganization_type(org.getOrganizationType());
        resp.setUser_id(org.getUserId());
        resp.setOrganization_source(org.getOrganizationSource());
        if (org.getUserId() != null) {
            userRepository.findById(org.getUserId()).ifPresent(user ->
                    resp.setApplicant_name(fullName(user)));
        }
        if (org.getProfilePicData() != null && org.getProfilePicData().length > 0) {
            resp.setProfile_pic("/api/organizations/" + org.getId() + "/profile-pic");
        }
        if (org.getSupportingDocData() != null && org.getSupportingDocData().length > 0) {
            resp.setSupporting_doc("/api/organizations/" + org.getId() + "/supporting-doc");
            List<String> documents = new ArrayList<>();
            documents.add(org.getSupportingDocName() != null ? org.getSupportingDocName() : "Supporting document");
            resp.setSupporting_documents(documents);
        }
        resp.setVerification_status(org.getVerificationStatus());
        resp.setVerification_date(org.getVerificationDate());
        resp.setRejection_reason(org.getRejectionReason());
        resp.setCreated_at(org.getCreatedAt());
        resp.setUpdated_at(org.getUpdatedAt());
        if (org.getVerifiedByAdmin() != null) {
            userRepository.findById(org.getVerifiedByAdmin()).ifPresent(admin ->
                    resp.setVerified_by_admin(fullName(admin)));
        }
        return resp;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
