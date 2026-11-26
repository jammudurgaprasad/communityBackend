package com.tcs.organizerverification.service;

import com.tcs.common.Role;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ForbiddenException;
import com.tcs.exception.exception.UnauthorizedException;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.service.UserOrganizationService;
import com.tcs.organizerverification.dto.VerificationApplyRequest;
import com.tcs.organizerverification.dto.VerificationResponse;
import com.tcs.organizerverification.entity.OrganizerVerification;
import com.tcs.organizerverification.exception.VerificationNotFoundException;
import com.tcs.organizerverification.repository.OrganizerVerificationRepository;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizerVerificationService {

    private final OrganizerVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final UserOrganizationService userOrganizationService;

    public OrganizerVerificationService(OrganizerVerificationRepository verificationRepository,
                                        UserRepository userRepository,
                                        UserOrganizationService userOrganizationService) {
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
        this.userOrganizationService = userOrganizationService;
    }

    public VerificationResponse apply(VerificationApplyRequest req, org.springframework.web.multipart.MultipartFile supportingDoc) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new UnauthorizedException("Please sign in to apply");

        if (Role.USER_ORGANIZER.equalsIgnoreCase(CurrentUser.getRole())) {
            throw new BadRequestException("You are already an approved user organizer");
        }

        for (OrganizerVerification existing : verificationRepository.findByUserId(userId)) {
            if ("PENDING".equalsIgnoreCase(existing.getVerificationStatus())) {
                throw new BadRequestException("Your organizer application is already pending review");
            }
            if ("APPROVED".equalsIgnoreCase(existing.getVerificationStatus())) {
                throw new BadRequestException("You are already an approved organizer");
            }
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User account not found"));

        VerificationApplyRequest request = req != null ? req : new VerificationApplyRequest();
        if (request.getConsent() != null && !request.getConsent()) {
            throw new BadRequestException("Please agree to the consent before submitting");
        }
        if (supportingDoc == null || supportingDoc.isEmpty()) {
            throw new BadRequestException("A supporting document is required");
        }
        long maxBytes = 5L * 1024 * 1024;
        if (supportingDoc.getSize() > maxBytes) {
            throw new BadRequestException("Supporting document must be 5 MB or smaller");
        }

        OrganizerVerification verification = new OrganizerVerification();
        verification.setUserId(userId);
        verification.setOrganizationName(request.getOrganization_name() != null && !request.getOrganization_name().isBlank()
                ? request.getOrganization_name().trim() : fullName(user) + " Events");
        verification.setOrganizationDescription(request.getOrganization_description() != null && !request.getOrganization_description().isBlank()
                ? request.getOrganization_description().trim() : user.getBio());
        verification.setOrganizationType(request.getOrganization_type() != null && !request.getOrganization_type().isBlank()
                ? request.getOrganization_type().trim() : "Community Organizer");
        verification.setContactEmail(request.getContact_email() != null && !request.getContact_email().isBlank()
                ? request.getContact_email().trim() : user.getEmailId());
        verification.setContactPhone(request.getContact_phone() != null && !request.getContact_phone().isBlank()
                ? request.getContact_phone().trim() : user.getPhoneNumber());
        verification.setWebsiteUrl(request.getWebsite_url());
        verification.setRemarks(request.getRemarks());
        try {
            verification.setSupportingDoc(supportingDoc.getBytes());
        } catch (java.io.IOException e) {
            throw new BadRequestException("Unable to read the supporting document");
        }
        verification.setSupportingDocName(supportingDoc.getOriginalFilename());
        verification.setSupportingDocMimeType(supportingDoc.getContentType());
        verification.setVerificationStatus("PENDING");

        verification = verificationRepository.save(verification);
        userOrganizationService.createPendingForUser(userId, verification);

        return toResponse(verification);
    }

    public VerificationResponse getMyApplication() {
        Long userId = CurrentUser.getId();
        if (userId == null) return null;
        List<OrganizerVerification> applications = verificationRepository.findByUserId(userId);
        return applications.isEmpty() ? null : toResponse(applications.get(0));
    }

    public OrganizerVerification getVerificationDocument(Long id) {
        requireAdmin();
        return find(id);
    }

    public List<VerificationResponse> getAllVerifications() {
        return verificationRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<VerificationResponse> getPendingVerifications() {
        return verificationRepository.findByVerificationStatus("PENDING").stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Admin acceptance promotes the citizen, verifies their organization row,
     * and links the organizer identity used for event creation.
     */
    public VerificationResponse approveVerification(Long id) {
        requireAdmin();
        OrganizerVerification verification = find(id);
        Organization organization = userOrganizationService.findByUserId(verification.getUserId())
                .orElseThrow(() -> new BadRequestException("Pending organization not found for this application"));
        userOrganizationService.approveForUser(organization, CurrentUser.getId(), verification);
        return toResponse(verification);
    }

    public VerificationResponse rejectVerification(Long id, String reason) {
        requireAdmin();
        OrganizerVerification verification = find(id);
        Organization organization = userOrganizationService.findByUserId(verification.getUserId()).orElse(null);
        if (organization != null) {
            userOrganizationService.rejectForUser(organization, CurrentUser.getId(), reason, verification);
        } else {
            verification.setVerificationStatus("REJECTED");
            verification.setVerifiedByAdmin(CurrentUser.getId());
            verification.setRemarks(reason);
            verificationRepository.save(verification);
        }
        return toResponse(verification);
    }

    private OrganizerVerification find(Long id) {
        return verificationRepository.findById(id)
                .orElseThrow(() -> new VerificationNotFoundException("Verification not found with id: " + id));
    }

    private void requireAdmin() {
        if (!Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole())) {
            throw new ForbiddenException("Only an administrator can review organizer applications");
        }
    }

    public VerificationResponse toResponse(OrganizerVerification v) {
        VerificationResponse response = new VerificationResponse();
        response.setId(v.getId());
        response.setUser_id(v.getUserId());
        response.setOrganization_name(v.getOrganizationName());
        response.setOrganization_description(v.getOrganizationDescription());
        response.setOrganization_type(v.getOrganizationType());
        response.setContact_email(v.getContactEmail());
        response.setContact_phone(v.getContactPhone());
        response.setWebsite_url(v.getWebsiteUrl());
        response.setRemarks(v.getRemarks());
        response.setSupporting_doc_name(v.getSupportingDocName());
        response.setVerification_status(v.getVerificationStatus());
        response.setVerification_date(v.getVerificationDate());
        response.setApplication_date(v.getApplicationDate());
        response.setCreated_at(v.getCreatedAt());

        userOrganizationService.findByUserId(v.getUserId()).ifPresent(organization ->
                response.setOrganization_id(organization.getId()));

        userRepository.findById(v.getUserId()).ifPresent(user -> {
            response.setUser_name(fullName(user));
            response.setUser_email(user.getEmailId());
        });
        if (v.getVerifiedByAdmin() != null) {
            userRepository.findById(v.getVerifiedByAdmin())
                    .ifPresent(admin -> response.setVerified_by_admin(fullName(admin)));
        }
        return response;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
