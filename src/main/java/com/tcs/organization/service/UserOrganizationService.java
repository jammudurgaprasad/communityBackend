package com.tcs.organization.service;

import com.tcs.common.Role;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.organizerverification.entity.OrganizerVerification;
import com.tcs.organizerverification.repository.OrganizerVerificationRepository;
import com.tcs.security.PasswordUtil;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Maintains the single organization row owned by a user-organizer.
 *
 * <p>A citizen's organizer application immediately creates a PENDING row in the
 * organizations table with organization_source=USER, so the admin organization
 * review queue can accept or reject it. Acceptance promotes the user to
 * USER_ORGANIZER, verifies the organization, links the organizer identity, and
 * mirrors the decision back to the application. The user_id unique database
 * index guarantees one organization per user.</p>
 */
@Service
public class UserOrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizerRepository organizerRepository;
    private final OrganizerVerificationRepository verificationRepository;
    private final UserRepository userRepository;

    public UserOrganizationService(OrganizationRepository organizationRepository,
                                   OrganizerRepository organizerRepository,
                                   OrganizerVerificationRepository verificationRepository,
                                   UserRepository userRepository) {
        this.organizationRepository = organizationRepository;
        this.organizerRepository = organizerRepository;
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
    }

    public Optional<Organization> findByUserId(Long userId) {
        return organizationRepository.findByUserId(userId);
    }

    public Optional<OrganizerVerification> findLatestVerification(Long userId) {
        if (userId == null) return Optional.empty();
        return verificationRepository.findByUserId(userId).stream().findFirst();
    }

    /**
     * A citizen may apply while their own USER organization is still pending or
     * was previously rejected (re-application reuses the same row). Verified
     * organizations and organizations owned by another account still conflict.
     */
    public void assertUserCanApply(Long userId, String email) {
        if (userId == null) {
            throw new BadRequestException("A signed-in user is required to apply");
        }
        Optional<Organization> owned = organizationRepository.findByUserId(userId);
        if (owned.isPresent()) {
            Organization organization = owned.get();
            boolean reusable = "USER".equalsIgnoreCase(organization.getOrganizationSource())
                    && !"VERIFIED".equalsIgnoreCase(organization.getVerificationStatus());
            if (!reusable) {
                throw new ConflictException("This user already owns an organization and cannot register another one");
            }
        }
        if (email != null && !email.isBlank()) {
            Optional<Organization> byEmail = organizationRepository.findByEmailId(email.trim());
            if (byEmail.isPresent() && !userId.equals(byEmail.get().getUserId())) {
                throw new ConflictException("An organization with this email address already exists");
            }
        }
    }

    /**
     * Creates or refreshes the pending user organization from an application so
     * it appears in the admin review queue before any event is listed.
     */
    public Organization createPendingForUser(Long userId, OrganizerVerification verification) {
        if (userId == null || verification == null) {
            throw new BadRequestException("An organizer application is required");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User account not found"));

        String email = firstNonBlank(verification.getContactEmail(), user.getEmailId())
                .trim().toLowerCase();
        assertUserCanApply(userId, email);

        Optional<Organization> existing = organizationRepository.findByUserId(userId);
        Organization organization = existing.orElseGet(Organization::new);
        boolean isNew = existing.isEmpty();

        if (isNew) {
            organization.setUserId(userId);
            organization.setOrganizationSource("USER");
            organization.setRegistrationNumber("USER-ORG-" + userId);
            organization.setPassword(PasswordUtil.hashPassword(UUID.randomUUID().toString()));
            organization.setCreatedAt(LocalDateTime.now());
            if (user.getProfilePicData() != null && user.getProfilePicData().length > 0) {
                organization.setProfilePicData(user.getProfilePicData());
                organization.setProfilePicMimeType(user.getProfilePicMimeType());
            }
        }

        applyApplicationDetails(organization, user, verification, email);
        organization.setVerificationStatus("PENDING");
        organization.setVerifiedByAdmin(null);
        organization.setVerificationDate(null);
        organization.setRejectionReason(null);
        organization.setUpdatedAt(LocalDateTime.now());
        return organizationRepository.save(organization);
    }

    /**
     * Shared acceptance routine used by both admin review screens.
     */
    public Organization approveForUser(Organization organization, Long adminId,
                                       OrganizerVerification verification) {
        requireUserOrganization(organization);

        if (verification != null) {
            verification.setVerificationStatus("APPROVED");
            verification.setVerifiedByAdmin(adminId);
            verification.setVerificationDate(LocalDate.now());
            verificationRepository.save(verification);
        }

        organization.setVerificationStatus("VERIFIED");
        organization.setVerifiedByAdmin(adminId);
        organization.setVerificationDate(LocalDate.now());
        organization.setRejectionReason(null);
        organization.setUpdatedAt(LocalDateTime.now());
        Organization saved = organizationRepository.save(organization);

        User user = userRepository.findById(saved.getUserId())
                .orElseThrow(() -> new BadRequestException("User account not found"));
        user.setRole(Role.USER_ORGANIZER);
        userRepository.save(user);

        Organizer organizer = organizerRepository.findByUserId(saved.getUserId())
                .orElseGet(() -> organizerRepository.findByOrgId(saved.getId()).orElse(null));
        if (organizer == null) {
            organizer = new Organizer();
            organizer.setCreatedAt(LocalDateTime.now());
        }
        organizer.setOrganizerType("USER");
        organizer.setUserId(saved.getUserId());
        organizer.setOrgId(saved.getId());
        organizerRepository.save(organizer);

        return saved;
    }

    /**
     * Shared rejection routine used by both admin review screens. The citizen
     * keeps the CITIZEN role and may re-apply from Settings.
     */
    public Organization rejectForUser(Organization organization, Long adminId, String reason,
                                      OrganizerVerification verification) {
        requireUserOrganization(organization);

        if (verification != null) {
            verification.setVerificationStatus("REJECTED");
            verification.setVerifiedByAdmin(adminId);
            verification.setVerificationDate(LocalDate.now());
            verification.setRemarks(reason);
            verificationRepository.save(verification);
        }

        organization.setVerificationStatus("UNVERIFIED");
        organization.setVerifiedByAdmin(adminId);
        organization.setVerificationDate(LocalDate.now());
        organization.setRejectionReason(reason);
        organization.setUpdatedAt(LocalDateTime.now());
        return organizationRepository.save(organization);
    }

    /**
     * Legacy fallback for an approved application that has no organization yet.
     * Normal submissions now create the row in createPendingForUser().
     */
    public Organization ensureForUser(Long userId) {
        if (userId == null) {
            throw new BadRequestException("A signed-in user is required to create an organization");
        }
        Optional<Organization> existing = organizationRepository.findByUserId(userId);
        if (existing.isPresent()) {
            Organization organization = existing.get();
            if ("USER".equalsIgnoreCase(organization.getOrganizationSource())
                    && !"VERIFIED".equalsIgnoreCase(organization.getVerificationStatus())) {
                throw new BadRequestException("Your organization is still pending admin approval");
            }
            return organization;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User account not found"));
        OrganizerVerification verification = approvedVerification(userId)
                .orElseThrow(() -> new BadRequestException("An approved organizer application is required before listing events"));

        Organization organization = new Organization();
        organization.setUserId(userId);
        organization.setOrganizationSource("USER");
        organization.setRegistrationNumber("USER-ORG-" + userId);
        organization.setPassword(PasswordUtil.hashPassword(UUID.randomUUID().toString()));
        organization.setCreatedAt(LocalDateTime.now());
        if (user.getProfilePicData() != null && user.getProfilePicData().length > 0) {
            organization.setProfilePicData(user.getProfilePicData());
            organization.setProfilePicMimeType(user.getProfilePicMimeType());
        }
        String email = firstNonBlank(verification.getContactEmail(), user.getEmailId())
                .trim().toLowerCase();
        applyApplicationDetails(organization, user, verification, email);
        organization.setVerificationStatus("VERIFIED");
        organization.setVerifiedByAdmin(verification.getVerifiedByAdmin());
        organization.setVerificationDate(verification.getVerificationDate() != null
                ? verification.getVerificationDate() : LocalDate.now());
        organization.setUpdatedAt(LocalDateTime.now());
        return organizationRepository.save(organization);
    }

    private void requireUserOrganization(Organization organization) {
        if (organization == null || organization.getUserId() == null
                || !"USER".equalsIgnoreCase(organization.getOrganizationSource())) {
            throw new BadRequestException("This organization is not owned by a user organizer");
        }
    }

    private void applyApplicationDetails(Organization organization, User user,
                                         OrganizerVerification verification, String email) {
        organization.setOrganizationName(firstNonBlank(verification.getOrganizationName(), fullName(user) + " Events"));
        organization.setOrganizationType(firstNonBlank(verification.getOrganizationType(), "User Organization"));
        organization.setDescription(firstNonBlank(verification.getOrganizationDescription(), user.getBio()));
        organization.setEmailId(email);
        organization.setPhoneNo(firstNonBlank(verification.getContactPhone(), user.getPhoneNumber()));
        organization.setWebsiteUrl(verification.getWebsiteUrl());
        organization.setStartDate(verification.getApplicationDate() != null
                ? verification.getApplicationDate() : LocalDate.now());
        organization.setOrganizationAddress(firstNonBlank(user.getAddress(), "Address not provided"));
        organization.setState(user.getState());
        organization.setPincode(user.getPincode());
        if (verification.getSupportingDoc() != null && verification.getSupportingDoc().length > 0) {
            organization.setSupportingDocData(verification.getSupportingDoc());
            organization.setSupportingDocName(verification.getSupportingDocName());
            organization.setSupportingDocMimeType(verification.getSupportingDocMimeType());
        }
    }

    private Optional<OrganizerVerification> approvedVerification(Long userId) {
        List<OrganizerVerification> applications = verificationRepository.findByUserId(userId);
        return applications.stream()
                .filter(verification -> "APPROVED".equalsIgnoreCase(verification.getVerificationStatus()))
                .findFirst();
    }

    private String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.isBlank() ? preferred.trim() : fallback;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }
}
