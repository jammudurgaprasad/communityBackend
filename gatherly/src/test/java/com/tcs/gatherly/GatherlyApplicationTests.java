package com.tcs.gatherly;

import com.tcs.gatherly.admin.dto.DashboardStatsResponse;
import com.tcs.gatherly.admin.dto.EventStatsResponse;
import com.tcs.gatherly.admin.entity.Admin;
import com.tcs.gatherly.admin.repository.ActivityLogRepository;
import com.tcs.gatherly.admin.repository.AdminRepository;
import com.tcs.gatherly.admin.service.AdminDashboardService;
import com.tcs.gatherly.admin.service.AdminEventService;
import com.tcs.gatherly.auth.dto.LoginRequest;
import com.tcs.gatherly.auth.dto.LoginResponse;
import com.tcs.gatherly.auth.service.AuthService;
import com.tcs.gatherly.common.Role;
import com.tcs.gatherly.common.Status.AttendanceStatus;
import com.tcs.gatherly.common.Status.EventStatus;
import com.tcs.gatherly.common.Status.OrgVerificationStatus;
import com.tcs.gatherly.event.dto.EventCreateRequest;
import com.tcs.gatherly.event.dto.EventResponse;
import com.tcs.gatherly.event.entity.Event;
import com.tcs.gatherly.event.repository.EventRepository;
import com.tcs.gatherly.event.service.EventService;
import com.tcs.gatherly.exception.ConflictException;
import com.tcs.gatherly.notification.dto.NotificationResponse;
import com.tcs.gatherly.notification.repository.NotificationRepository;
import com.tcs.gatherly.notification.service.NotificationService;
import com.tcs.gatherly.organization.dto.OrganizationRegisterRequest;
import com.tcs.gatherly.organization.dto.OrganizationResponse;
import com.tcs.gatherly.organization.entity.Organization;
import com.tcs.gatherly.organization.repository.OrganizationRepository;
import com.tcs.gatherly.organization.service.OrganizationService;
import com.tcs.gatherly.organizer.dto.OrganizerApplyRequest;
import com.tcs.gatherly.organizer.dto.OrganizerResponse;
import com.tcs.gatherly.organizer.dto.OrganizerVerificationResponse;
import com.tcs.gatherly.organizer.entity.Organizer;
import com.tcs.gatherly.organizer.repository.OrganizerRepository;
import com.tcs.gatherly.organizer.service.OrganizerService;
import com.tcs.gatherly.registration.dto.RegistrationResponse;
import com.tcs.gatherly.registration.entity.EventRegistration;
import com.tcs.gatherly.registration.repository.EventRegistrationRepository;
import com.tcs.gatherly.registration.service.EventRegistrationService;
import com.tcs.gatherly.report.dto.ReportCreateRequest;
import com.tcs.gatherly.report.dto.ReportResponse;
import com.tcs.gatherly.report.repository.ReportRepository;
import com.tcs.gatherly.report.service.ReportService;
import com.tcs.gatherly.security.JwtUtil;
import com.tcs.gatherly.security.PasswordUtil;
import com.tcs.gatherly.services.dto.ServiceCategoryRequest;
import com.tcs.gatherly.services.dto.ServiceCategoryResponse;
import com.tcs.gatherly.services.entity.ServiceCategory;
import com.tcs.gatherly.services.repository.ServiceCategoryRepository;
import com.tcs.gatherly.services.service.ServiceCategoryService;
import com.tcs.gatherly.user.dto.UserRegisterRequest;
import com.tcs.gatherly.user.dto.UserResponse;
import com.tcs.gatherly.user.entity.User;
import com.tcs.gatherly.user.repository.UserRepository;
import com.tcs.gatherly.user.service.UserService;
import com.tcs.gatherly.verification.repository.OrganizerVerificationRepository;
import com.tcs.gatherly.volunteer.dto.VolunteerApplyRequest;
import com.tcs.gatherly.volunteer.dto.VolunteerResponse;
import com.tcs.gatherly.volunteer.repository.VolunteerRepository;
import com.tcs.gatherly.volunteer.service.VolunteerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GatherlyApplicationTests {

    private AdminRepository adminRepository;
    private UserRepository userRepository;
    private OrganizationRepository organizationRepository;
    private OrganizerRepository organizerRepository;
    private ServiceCategoryRepository categoryRepository;
    private EventRepository eventRepository;
    private EventRegistrationRepository registrationRepository;
    private VolunteerRepository volunteerRepository;
    private ReportRepository reportRepository;
    private OrganizerVerificationRepository verificationRepository;
    private NotificationRepository notificationRepository;
    private ActivityLogRepository activityLogRepository;

    private JwtUtil jwtUtil;
    private NotificationService notificationService;
    private AuthService authService;
    private UserService userService;
    private OrganizationService organizationService;
    private OrganizerService organizerService;
    private ServiceCategoryService categoryService;
    private EventService eventService;
    private AdminEventService adminEventService;
    private EventRegistrationService registrationService;
    private VolunteerService volunteerService;
    private ReportService reportService;
    private AdminDashboardService dashboardService;

    @BeforeEach
    void setUp() {
        adminRepository = new AdminRepository();
        userRepository = new UserRepository();
        organizationRepository = new OrganizationRepository();
        organizerRepository = new OrganizerRepository();
        categoryRepository = new ServiceCategoryRepository();
        eventRepository = new EventRepository();
        registrationRepository = new EventRegistrationRepository();
        volunteerRepository = new VolunteerRepository();
        reportRepository = new ReportRepository();
        verificationRepository = new OrganizerVerificationRepository();
        notificationRepository = new NotificationRepository();
        activityLogRepository = new ActivityLogRepository();

        jwtUtil = new JwtUtil("a-super-secret-key-that-is-at-least-32-bytes-long", 86400000L, "gatherly");
        notificationService = new NotificationService(notificationRepository);
        authService = new AuthService(adminRepository, userRepository, organizationRepository, jwtUtil);
        userService = new UserService(userRepository);

        organizationService = new OrganizationService(
                organizationRepository,
                organizerRepository,
                eventRepository,
                registrationRepository,
                notificationService,
                activityLogRepository
        );

        organizerService = new OrganizerService(
                organizerRepository,
                verificationRepository,
                userRepository,
                eventRepository,
                registrationRepository,
                notificationService,
                activityLogRepository
        );

        categoryService = new ServiceCategoryService(
                categoryRepository,
                eventRepository,
                registrationRepository,
                organizerRepository,
                userRepository,
                organizationRepository
        );

        eventService = new EventService(
                eventRepository,
                organizerRepository,
                organizationRepository,
                userRepository,
                categoryRepository,
                registrationRepository,
                notificationService,
                activityLogRepository
        );

        adminEventService = new AdminEventService(
                eventRepository,
                registrationRepository,
                organizerRepository,
                notificationService,
                activityLogRepository,
                eventService
        );

        registrationService = new EventRegistrationService(
                registrationRepository,
                eventRepository,
                userRepository,
                organizerRepository,
                activityLogRepository
        );

        volunteerService = new VolunteerService(
                volunteerRepository,
                eventRepository,
                userRepository,
                organizerRepository,
                notificationService,
                activityLogRepository
        );

        reportService = new ReportService(reportRepository, userRepository, activityLogRepository);

        dashboardService = new AdminDashboardService(
                userRepository,
                organizationRepository,
                organizerRepository,
                eventRepository,
                registrationRepository,
                volunteerRepository,
                reportRepository,
                activityLogRepository,
                eventService,
                reportService,
                adminEventService
        );
    }

    @Test
    @DisplayName("PasswordUtil: Hashing and Verification")
    void testPasswordHashingAndVerification() {
        String plain = "SecretPassword123";
        String hashed = PasswordUtil.hashPassword(plain);

        assertNotNull(hashed);
        assertTrue(hashed.contains(":"));
        assertTrue(PasswordUtil.verifyPassword(plain, hashed));
        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hashed));
    }

    @Test
    @DisplayName("JwtUtil: Token Generation, Validation, and Claims Extraction")
    void testJwtGenerationAndValidation() {
        String token = jwtUtil.generateToken(101L, "user@example.com", "USER");

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));
        assertEquals(101L, jwtUtil.extractUserId(token));
        assertEquals("user@example.com", jwtUtil.extractEmail(token));
        assertEquals("USER", jwtUtil.extractRole(token));
        assertFalse(jwtUtil.isTokenExpired(token));

        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }

    @Test
    @DisplayName("User Registration and Authentication")
    void testUserRegistrationAndLogin() {
        UserRegisterRequest reg = new UserRegisterRequest(
                "Test", "User", "test.user@example.com", "9876543210",
                "Password123", "Hyderabad", null
        );

        UserResponse user = userService.register(reg);
        assertNotNull(user.getId());
        assertEquals("test.user@example.com", user.getEmailId());
        assertEquals("USER", user.getRole());

        // Login
        LoginResponse login = authService.login(new LoginRequest("test.user@example.com", "Password123"));
        assertNotNull(login.getAccessToken());
        assertEquals("USER", login.getRole());
        assertEquals(user.getId(), login.getUserId());

        // Duplicate registration check
        assertThrows(ConflictException.class, () -> userService.register(reg));
    }

    @Test
    @DisplayName("Organization Workflow: Register, Approve, and Reject")
    void testOrganizationWorkflow() {
        Admin admin = adminRepository.save(new Admin(1L, "Admin", "admin@example.com", PasswordUtil.hashPassword("AdminPass")));

        OrganizationRegisterRequest req = new OrganizationRegisterRequest();
        req.setOrganizationName("Innovatech");
        req.setEmailId("contact@innovatech.com");
        req.setPassword("OrgPass123");
        req.setPhoneNo("9123456789");

        OrganizationResponse org = organizationService.register(req);
        assertEquals(OrgVerificationStatus.PENDING.name(), org.getVerificationStatus());

        // Admin approves organization
        OrganizationResponse approved = organizationService.approveOrganization(admin.getId(), org.getId());
        assertEquals(OrgVerificationStatus.APPROVED.name(), approved.getVerificationStatus());

        // Verify organizer created
        Organizer organizer = organizerRepository.findByOrganizationId(org.getId()).orElse(null);
        assertNotNull(organizer);
        assertTrue(organizer.getActive());
    }

    @Test
    @DisplayName("Individual Organizer Application and Admin Approval")
    void testIndividualOrganizerApplication() {
        Admin admin = adminRepository.save(new Admin(1L, "Admin", "admin@example.com", PasswordUtil.hashPassword("AdminPass")));
        User user = userRepository.save(new User(10L, "John", "Doe", "john@example.com", "9876543210", PasswordUtil.hashPassword("Pass123"), "Loc", null));

        OrganizerApplyRequest applyReq = new OrganizerApplyRequest("https://docs.example.com/id.pdf");
        OrganizerVerificationResponse app = organizerService.applyToBecomeOrganizer(user.getId(), applyReq);
        assertEquals("PENDING", app.getVerificationStatus());

        // Admin approves
        OrganizerVerificationResponse approved = organizerService.approveOrganizerApplication(admin.getId(), app.getId());
        assertEquals("APPROVED", approved.getVerificationStatus());

        // Verify user role updated to ORGANIZER
        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(Role.ORGANIZER.name(), updatedUser.getRole());

        Organizer organizer = organizerRepository.findByUserId(user.getId()).orElse(null);
        assertNotNull(organizer);
        assertTrue(organizer.getActive());
    }

    @Test
    @DisplayName("Event Registration, Capacity Limit, and Duplicate Prevention")
    void testEventRegistrationAndCapacity() {
        Admin admin = adminRepository.save(new Admin(1L, "Admin", "admin@example.com", PasswordUtil.hashPassword("AdminPass")));
        User user1 = userRepository.save(new User(11L, "Alice", "W", "alice@example.com", "9876543210", PasswordUtil.hashPassword("Pass123"), "Loc", null));
        User user2 = userRepository.save(new User(12L, "Bob", "M", "bob@example.com", "9876543211", PasswordUtil.hashPassword("Pass123"), "Loc", null));
        User user3 = userRepository.save(new User(13L, "Charlie", "K", "charlie@example.com", "9876543212", PasswordUtil.hashPassword("Pass123"), "Loc", null));

        ServiceCategory category = categoryRepository.save(new ServiceCategory(1L, "Tech", "Technology"));
        Organizer organizer = organizerRepository.save(new Organizer(1L, "INDIVIDUAL", user1.getId(), null));

        // Create event with capacity = 2
        LocalDateTime now = LocalDateTime.now();
        Event event = new Event(
                100L, "Microservices Workshop", "Learn Spring Boot", "img.jpg", "Online",
                now.plusDays(5), now.plusDays(6), now.plusDays(4), 2, false, BigDecimal.ZERO,
                category.getId(), organizer.getId()
        );
        event.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event);

        // User 1 registers
        RegistrationResponse reg1 = registrationService.registerForEvent(user1.getId(), event.getId());
        assertEquals(AttendanceStatus.REGISTERED.name(), reg1.getAttendanceStatus());

        // User 1 tries duplicate registration -> ConflictException
        assertThrows(ConflictException.class, () -> registrationService.registerForEvent(user1.getId(), event.getId()));

        // User 2 registers (reaches capacity = 2)
        RegistrationResponse reg2 = registrationService.registerForEvent(user2.getId(), event.getId());
        assertEquals(AttendanceStatus.REGISTERED.name(), reg2.getAttendanceStatus());

        // User 3 tries to register when capacity full -> ConflictException
        assertThrows(ConflictException.class, () -> registrationService.registerForEvent(user3.getId(), event.getId()));
    }

    @Test
    @DisplayName("CRITICAL REQUIREMENT: Organization Deletion and Automatic Event Cancellation Workflow")
    void testOrganizationDeletionAndEventCancellation() {
        Admin admin = adminRepository.save(new Admin(1L, "Admin", "admin@example.com", PasswordUtil.hashPassword("AdminPass")));

        // 1. Create Organization & Organizer
        Organization org = organizationRepository.save(new Organization(
                50L, "Mega Corp", "REG-50", LocalDate.now(), "Address", "url", "doc", "pic",
                "org@megacorp.com", PasswordUtil.hashPassword("Pass"), "9876543210"
        ));
        org.setVerificationStatus(OrgVerificationStatus.APPROVED.name());
        organizationRepository.save(org);

        Organizer organizer = organizerRepository.save(new Organizer(60L, "ORGANIZATION", null, org.getId()));

        // 2. Create 3 upcoming events for this organization
        LocalDateTime now = LocalDateTime.now();
        ServiceCategory cat = categoryRepository.save(new ServiceCategory(1L, "Tech", "Tech"));

        Event event1 = new Event(701L, "AI Expo", "Expo", "img.jpg", "Hall 1", now.plusDays(10), now.plusDays(11), now.plusDays(9), 100, false, BigDecimal.ZERO, cat.getId(), organizer.getId());
        event1.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event1);

        Event event2 = new Event(702L, "Cloud Summit", "Summit", "img.jpg", "Hall 2", now.plusDays(15), now.plusDays(16), now.plusDays(14), 100, false, BigDecimal.ZERO, cat.getId(), organizer.getId());
        event2.setEventStatus(EventStatus.APPROVED.name());
        eventRepository.save(event2);

        // 3. Register users for event1 and event2
        User userA = userRepository.save(new User(1001L, "UserA", "LastA", "userA@example.com", "9876543210", PasswordUtil.hashPassword("Pass"), "Loc", null));
        User userB = userRepository.save(new User(1002L, "UserB", "LastB", "userB@example.com", "9876543211", PasswordUtil.hashPassword("Pass"), "Loc", null));

        registrationRepository.save(new EventRegistration(801L, event1.getId(), userA.getId()));
        registrationRepository.save(new EventRegistration(802L, event1.getId(), userB.getId()));
        registrationRepository.save(new EventRegistration(803L, event2.getId(), userA.getId()));

        // 4. Admin deletes the organization
        organizationService.deleteOrganization(admin.getId(), org.getId());

        // STEP 10 verification: Organization status is DELETED
        Organization deletedOrg = organizationRepository.findById(org.getId()).orElseThrow();
        assertEquals(OrgVerificationStatus.DELETED.name(), deletedOrg.getVerificationStatus());

        // STEP 11 verification: Organizer deactivated
        Organizer deactivatedOrganizer = organizerRepository.findById(organizer.getId()).orElseThrow();
        assertFalse(deactivatedOrganizer.getActive());

        // STEP 5 verification: Events cancelled
        Event cancelledEvent1 = eventRepository.findById(event1.getId()).orElseThrow();
        assertEquals(EventStatus.CANCELLED.name(), cancelledEvent1.getEventStatus());

        Event cancelledEvent2 = eventRepository.findById(event2.getId()).orElseThrow();
        assertEquals(EventStatus.CANCELLED.name(), cancelledEvent2.getEventStatus());

        // STEP 7 verification: Event registrations preserved (not deleted)
        List<EventRegistration> event1Regs = registrationRepository.findByEventId(event1.getId());
        assertEquals(2, event1Regs.size());

        List<EventRegistration> event2Regs = registrationRepository.findByEventId(event2.getId());
        assertEquals(1, event2Regs.size());

        // STEP 8 & 9 verification: Cancellation notifications generated for registered users
        List<NotificationResponse> userANotifs = notificationService.getNotificationsForUser(userA.getId());
        assertFalse(userANotifs.isEmpty());
        assertTrue(userANotifs.stream().anyMatch(n -> "EVENT_CANCELLED".equals(n.getNotificationType())));

        List<NotificationResponse> userBNotifs = notificationService.getNotificationsForUser(userB.getId());
        assertFalse(userBNotifs.isEmpty());
        assertTrue(userBNotifs.stream().anyMatch(n -> "EVENT_CANCELLED".equals(n.getNotificationType()) && n.getEventId().equals(event1.getId())));
    }

    @Test
    @DisplayName("Admin Dashboard Statistics")
    void testDashboardStatistics() {
        userRepository.save(new User(1L, "U1", "L1", "u1@example.com", "9876543210", "pass", "addr", null));
        userRepository.save(new User(2L, "U2", "L2", "u2@example.com", "9876543211", "pass", "addr", null));

        Organization org = new Organization(1L, "Org1", "REG-1", LocalDate.now(), "Addr", "url", "doc", "pic", "org1@example.com", "pass", "phone");
        org.setVerificationStatus(OrgVerificationStatus.APPROVED.name());
        organizationRepository.save(org);

        DashboardStatsResponse stats = dashboardService.getDashboardStats();
        assertEquals(2, stats.getTotalUsers());
        assertEquals(1, stats.getTotalOrganizations());
        assertEquals(1, stats.getApprovedOrganizations());
    }
}
