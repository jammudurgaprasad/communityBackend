package com.tcs.admin.service;

import com.tcs.admin.repository.ActivityLogRepository;
import com.tcs.admin.entity.ActivityLog;
import com.tcs.exception.exception.ConflictException;
import com.tcs.notification.service.NotificationService;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.exception.OrganizationNotFoundException;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organization.service.OrganizationService;
import com.tcs.organization.service.UserOrganizationService;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminOrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizerRepository organizerRepository;
    private final OrganizationService organizationService;
    private final UserOrganizationService userOrganizationService;
    private final ActivityLogRepository activityLogRepository;
    private final NotificationService notificationService;

    public AdminOrganizationService(OrganizationRepository organizationRepository,
                                    OrganizerRepository organizerRepository,
                                    OrganizationService organizationService,
                                    UserOrganizationService userOrganizationService,
                                    ActivityLogRepository activityLogRepository,
                                    NotificationService notificationService) {
        this.organizationRepository = organizationRepository;
        this.organizerRepository = organizerRepository;
        this.organizationService = organizationService;
        this.userOrganizationService = userOrganizationService;
        this.activityLogRepository = activityLogRepository;
        this.notificationService = notificationService;
    }

    public List<OrganizationResponse> getAllOrganizations(String status) {
        List<Organization> organizations = (status == null || status.isBlank())
                ? organizationRepository.findAll()
                : organizationRepository.findAllByStatus(status.toUpperCase());
        return organizations.stream().map(organizationService::toResponse).collect(Collectors.toList());
    }

    /**
     * Only an administrator can accept or reject an organization.
     */
    public OrganizationResponse approveOrganization(Long id) {
        Organization organization = find(id);
        if (organization.getUserId() != null) {
            Optional<Organization> owned = organizationRepository.findByUserId(organization.getUserId());
            if (owned.isPresent() && !owned.get().getId().equals(organization.getId())) {
                throw new ConflictException("This user already owns another organization");
            }
        }
        if (isUserOrganization(organization)) {
            Organization approved = userOrganizationService.approveForUser(
                    organization,
                    CurrentUser.getId(),
                    userOrganizationService.findLatestVerification(organization.getUserId()).orElse(null)
            );
            log("Approved user organization: " + approved.getOrganizationName());
            if (approved.getUserId() != null) {
                notificationService.sendNotification(approved.getUserId(), "Organization approved",
                        "Your organization '" + approved.getOrganizationName() + "' has been approved. You can now manage events as an organizer.",
                        "ORG_APPROVED", "/user-organizer/organizer-profile");
            }
            return organizationService.toResponse(approved);
        }

        organization.setVerificationStatus("VERIFIED");
        organization.setVerifiedByAdmin(CurrentUser.getId());
        organization.setVerificationDate(LocalDate.now());
        organization.setRejectionReason(null);
        organization.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(organization);

        if (organizerRepository.findByOrgId(id).isEmpty()) {
            Organizer organizer = new Organizer();
            organizer.setOrganizerType("ORGANIZATION");
            organizer.setOrgId(id);
            organizerRepository.save(organizer);
        }

        log("Approved organization: " + organization.getOrganizationName());
        notificationService.sendNotification(organization.getId(), "Organization approved",
                "Your organization '" + organization.getOrganizationName() + "' has been approved.",
                "ORG_APPROVED", "/organization/profile");
        return organizationService.toResponse(organization);
    }

    public OrganizationResponse rejectOrganization(Long id, String reason) {
        Organization organization = find(id);
        if (isUserOrganization(organization)) {
            Organization rejected = userOrganizationService.rejectForUser(
                    organization,
                    CurrentUser.getId(),
                    reason,
                    userOrganizationService.findLatestVerification(organization.getUserId()).orElse(null)
            );
            log("Rejected user organization: " + rejected.getOrganizationName()
                    + (reason != null ? " (" + reason + ")" : ""));
            return organizationService.toResponse(rejected);
        }

        organization.setVerificationStatus("UNVERIFIED");
        organization.setVerifiedByAdmin(CurrentUser.getId());
        organization.setVerificationDate(LocalDate.now());
        organization.setRejectionReason(reason);
        organization.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(organization);

        log("Rejected organization: " + organization.getOrganizationName()
                + (reason != null ? " (" + reason + ")" : ""));
        return organizationService.toResponse(organization);
    }

    private boolean isUserOrganization(Organization organization) {
        return organization.getUserId() != null
                && "USER".equalsIgnoreCase(organization.getOrganizationSource());
    }

    public OrganizationResponse updateVerification(Long id, String status, String reason) {
        if (status != null && (status.equalsIgnoreCase("VERIFIED") || status.equalsIgnoreCase("APPROVED"))) {
            return approveOrganization(id);
        }
        return rejectOrganization(id, reason != null ? reason : "Verification requirements were not met");
    }

    private Organization find(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found: " + id));
    }

    private void log(String action) {
        activityLogRepository.save(new ActivityLog(action,
                CurrentUser.getEmail() != null ? CurrentUser.getEmail() : "Administrator",
                "Organization verification"));
    }
}
