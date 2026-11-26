package com.tcs.admin.service;

import com.tcs.common.Status.OrgVerificationStatus;
import com.tcs.notification.service.NotificationService;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.exception.OrganizationNotFoundException;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organization.service.OrganizationService;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminOrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizerRepository organizerRepository;
    private final OrganizationService organizationService;
    private final AdminDashboardService dashboardService;
    private final NotificationService notificationService;

    public AdminOrganizationService(OrganizationRepository organizationRepository,
                                    OrganizerRepository organizerRepository,
                                    OrganizationService organizationService,
                                    AdminDashboardService dashboardService,
                                    NotificationService notificationService) {
        this.organizationRepository = organizationRepository;
        this.organizerRepository = organizerRepository;
        this.organizationService = organizationService;
        this.dashboardService = dashboardService;
        this.notificationService = notificationService;
    }

    public List<OrganizationResponse> getAllOrganizations() {
        return organizationRepository.findAll().stream()
                .map(organizationService::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Requirement: Admin only can accept or reject an organization.
     */
    public OrganizationResponse approveOrganization(Long id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found: " + id));

        org.setVerificationStatus(OrgVerificationStatus.APPROVED.name());
        org.setVerifiedByAdmin(CurrentUser.getId() != null ? CurrentUser.getId() : 1L);
        org.setVerificationDate(LocalDate.now());
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);

        // Automatically create an Organizer record for this approved organization
        if (organizerRepository.findByOrgId(id).isEmpty()) {
            organizerRepository.save(new Organizer(null, "ORGANIZATION", null, id));
        }

        dashboardService.logActivity("Approved organization: " + org.getOrganizationName(), CurrentUser.getEmail(), "Admin verified");
        return organizationService.toResponse(org);
    }

    public OrganizationResponse rejectOrganization(Long id, String reason) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found: " + id));

        org.setVerificationStatus(OrgVerificationStatus.REJECTED.name());
        org.setVerifiedByAdmin(CurrentUser.getId() != null ? CurrentUser.getId() : 1L);
        org.setVerificationDate(LocalDate.now());
        org.setRejectionRemarks(reason);
        org.setUpdatedAt(LocalDateTime.now());
        organizationRepository.save(org);

        dashboardService.logActivity("Rejected organization: " + org.getOrganizationName(), CurrentUser.getEmail(), "Reason: " + reason);
        return organizationService.toResponse(org);
    }
}
