package com.tcs.config;

import com.tcs.admin.entity.Admin;
import com.tcs.admin.repository.AdminRepository;
import com.tcs.common.Status.EventStatus;
import com.tcs.common.Status.OrgVerificationStatus;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.eventregistration.entity.EventRegistration;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.security.PasswordUtil;
import com.tcs.service.entity.ServiceCategory;
import com.tcs.service.repository.ServiceCategoryRepository;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ApplicationConfig config;
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizerRepository organizerRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;

    public DataInitializer(ApplicationConfig config,
                           AdminRepository adminRepository,
                           UserRepository userRepository,
                           OrganizationRepository organizationRepository,
                           OrganizerRepository organizerRepository,
                           ServiceCategoryRepository serviceCategoryRepository,
                           EventRepository eventRepository,
                           EventRegistrationRepository registrationRepository) {
        this.config = config;
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizerRepository = organizerRepository;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.count() > 0) return;

        // 1. Admin
        Admin admin = new Admin(1L, config.getAdminName(), config.getAdminEmail(), PasswordUtil.hashPassword(config.getAdminPassword()));
        adminRepository.save(admin);

        // 2. Service Categories
        ServiceCategory catTech = serviceCategoryRepository.save(new ServiceCategory(1L, "Technology", "Software, AI, Web and Coding meetups"));
        ServiceCategory catEdu = serviceCategoryRepository.save(new ServiceCategory(2L, "Education", "Workshops, Seminars and Academic Talks"));
        ServiceCategory catSports = serviceCategoryRepository.save(new ServiceCategory(3L, "Sports", "Tournaments, Marathons and Fitness"));
        ServiceCategory catCulture = serviceCategoryRepository.save(new ServiceCategory(4L, "Culture", "Art, Music, Dance and Festivals"));
        ServiceCategory catHealth = serviceCategoryRepository.save(new ServiceCategory(5L, "Health", "Blood drives, Wellness, and Medical camps"));
        ServiceCategory catEnv = serviceCategoryRepository.save(new ServiceCategory(6L, "Environment", "Tree plantation, Cleanup drives and Eco initiatives"));

        // 3. Sample Users
        User citizen1 = new User(1L, "Aarav", "Sharma", "aarav.sharma@example.com", "+91 98765 40000",
                PasswordUtil.hashPassword("User@123"), "Indiranagar, Bengaluru", "/assets/images/logo/gatherly-mark.svg", "CITIZEN");
        userRepository.save(citizen1);

        User citizen2 = new User(2L, "Meera", "Iyer", "meera.iyer@example.com", "+91 99887 12233",
                PasswordUtil.hashPassword("User@123"), "Koramangala, Bengaluru", "/assets/images/logo/gatherly-mark.svg", "CITIZEN");
        userRepository.save(citizen2);

        User userOrg = new User(3L, "Rohan", "Kapoor", "rohan.kapoor@example.com", "+91 91234 56789",
                PasswordUtil.hashPassword("User@123"), "MG Road, Pune", "/assets/images/logo/gatherly-mark.svg", "USER_ORGANIZER");
        userRepository.save(userOrg);

        // Organizer record for Rohan
        Organizer userOrganizerRecord = organizerRepository.save(new Organizer(1L, "USER", userOrg.getId(), null));

        // 4. Sample Organization (Approved)
        Organization org1 = new Organization(1L, "CareBridge Foundation", "NGO-KA-2021-0842", LocalDate.of(2021, 8, 12),
                "18 Green Avenue, Bengaluru", "https://example.org", "", "/assets/images/logo/gatherly-mark.svg",
                "hello@carebridge.org", "+91 98765 43210", PasswordUtil.hashPassword("Org@123"));
        org1.setVerificationStatus(OrgVerificationStatus.APPROVED.name());
        org1.setVerifiedByAdmin(admin.getId());
        org1.setVerificationDate(LocalDate.now().minusMonths(2));
        organizationRepository.save(org1);

        Organizer org1Organizer = organizerRepository.save(new Organizer(2L, "ORGANIZATION", null, org1.getId()));

        // Sample Organization (Pending Verification)
        Organization org2 = new Organization(2L, "Nayi Disha Collective", "NGO-MH-2026-0198", LocalDate.of(2024, 4, 10),
                "7 Marine Plaza, Mumbai", "https://example.org", "", "/assets/images/logo/gatherly-mark.svg",
                "team@nayidisha.org", "+91 98989 67676", PasswordUtil.hashPassword("Org@123"));
        org2.setVerificationStatus(OrgVerificationStatus.PENDING.name());
        organizationRepository.save(org2);

        // 5. Sample Events
        Event event1 = new Event();
        event1.setId(101L);
        event1.setTitle("City Clean-up & Tree Plantation Drive");
        event1.setShortDescription("Join community volunteers to plant 500 saplings and revitalize Cubbon Park.");
        event1.setEventImage("/assets/images/services/community.svg");
        event1.setLocation("Cubbon Park, Bengaluru");
        event1.setStartDatetime(LocalDateTime.now().plusDays(5).withHour(8).withMinute(0));
        event1.setEndDatetime(LocalDateTime.now().plusDays(5).withHour(12).withMinute(0));
        event1.setRegistrationDeadline(LocalDateTime.now().plusDays(4));
        event1.setCapacity(150);
        event1.setIsPaid(false);
        event1.setAmount(BigDecimal.ZERO);
        event1.setServiceId(catEnv.getId());
        event1.setOrganizerId(org1Organizer.getId());
        event1.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event1);

        Event event2 = new Event();
        event2.setId(102L);
        event2.setTitle("Open Source & AI Developer Hackathon");
        event2.setShortDescription("Build innovative local community tools using modern web tech and AI APIs.");
        event2.setEventImage("/assets/images/services/developer.svg");
        event2.setLocation("Tech Hub, Koramangala, Bengaluru");
        event2.setStartDatetime(LocalDateTime.now().plusDays(10).withHour(9).withMinute(0));
        event2.setEndDatetime(LocalDateTime.now().plusDays(11).withHour(18).withMinute(0));
        event2.setRegistrationDeadline(LocalDateTime.now().plusDays(8));
        event2.setCapacity(100);
        event2.setIsPaid(true);
        event2.setAmount(new BigDecimal("299.00"));
        event2.setServiceId(catTech.getId());
        event2.setOrganizerId(userOrganizerRecord.getId());
        event2.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event2);

        Event event3 = new Event();
        event3.setId(103L);
        event3.setTitle("Free Health & Blood Donation Camp");
        event3.setShortDescription("Comprehensive health check-up and voluntary blood donation drive.");
        event3.setEventImage("/assets/images/services/health.svg");
        event3.setLocation("Civic Center, Indiranagar, Bengaluru");
        event3.setStartDatetime(LocalDateTime.now().plusDays(14).withHour(10).withMinute(0));
        event3.setEndDatetime(LocalDateTime.now().plusDays(14).withHour(16).withMinute(0));
        event3.setRegistrationDeadline(LocalDateTime.now().plusDays(13));
        event3.setCapacity(200);
        event3.setIsPaid(false);
        event3.setAmount(BigDecimal.ZERO);
        event3.setServiceId(catHealth.getId());
        event3.setOrganizerId(org1Organizer.getId());
        event3.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event3);

        // 6. Sample Registration (Aarav registered for Event 101)
        registrationRepository.save(new EventRegistration(1L, event1.getId(), citizen1.getId()));
    }
}
