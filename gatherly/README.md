# Gatherly - Local Event Discovery & Event Management Platform

Gatherly is a production-ready Spring Boot REST API backend designed for discovering local community events, registering attendees, recruiting volunteers, and enabling both organizations and individual organizers to manage events with administrative oversight.

---

## 1. Project Overview & Objective

Many individuals miss out on local events happening in their communities due to fragmented information. Gatherly bridges this gap by providing:

1. **User Discovery & Participation**: Browse, search, and filter approved events by category, date, and location; register for events; cancel registrations; and apply to volunteer.
2. **Community Feedback**: Submit reports about inappropriate content or event inaccuracies for administrative resolution.
3. **Dual-Model Event Organization**:
   - **Organizations**: Register organizations with verifiable credentials, undergo administrative verification, and publish events.
   - **Individual Organizers**: Regular users can apply with supporting verification documents; upon administrative approval, they automatically transition to organizers while retaining their user identity.
4. **Administrative Governance**: Complete verification workflows for organizations and organizers, event approval/rejection pipelines, content moderation (reports), and real-time dashboard metrics.
5. **Cascading Event Governance (Critical Section 12 Rule)**: If an organization is deleted or deactivated by an administrator, all upcoming events are automatically cancelled, historical registrations are strictly preserved, and every registered attendee receives an automatic event cancellation notification.

---

## 2. Technologies Used & Architectural Constraints

- **Framework**: Spring Boot 4.1.2 (`spring-boot-starter-webmvc`)
- **Java Version**: Java 17+ (compiled and verified on JDK 22)
- **Zero External Dependencies**:
  - **No Spring Security**: Handled natively via custom `HandlerInterceptor`, `WebMvcConfigurer`, and custom `@RequireRoles` annotations.
  - **No External JWT Libraries**: 100% pure Java JWT implementation using `javax.crypto.Mac` (HMAC-SHA256) and `java.util.Base64`.
  - **No JPA / Hibernate / External Databases**: In-memory data store using thread-safe collections (`ConcurrentHashMap`, atomic generators).
  - **No Lombok**: Clean, transparent standard Java POJOs with full encapsulation.
  - **Cryptographic Security**: PBKDF2 with HMAC-SHA256 (`PBKDF2WithHmacSHA256`) and dynamic salt for password hashing and constant-time verification.

---

## 3. Package Structure

The project follows a clean, feature-driven package hierarchy rooted at `com.tcs.gatherly`:

```
src/main/java/com/tcs/gatherly/
├── GatherlyApplication.java
├── admin/
│   ├── controller/ (AdminDashboardController, AdminEventController)
│   ├── dto/        (DashboardStatsResponse, EventStatsResponse)
│   ├── entity/     (Admin, ActivityLog)
│   ├── repository/ (AdminRepository, ActivityLogRepository)
│   └── service/    (AdminDashboardService, AdminEventService)
├── auth/
│   ├── controller/ (AuthController)
│   ├── dto/        (LoginRequest, LoginResponse)
│   └── service/    (AuthService)
├── common/
│   ├── ApiResponse.java
│   ├── ErrorResponse.java
│   ├── IdGenerator.java
│   ├── Role.java
│   └── Status.java
├── config/
│   ├── ApplicationConfig.java
│   ├── DataInitializer.java
│   └── WebConfig.java
├── event/
│   ├── controller/ (EventController)
│   ├── dto/        (EventCreateRequest, EventUpdateRequest, EventRejectRequest, EventResponse)
│   ├── entity/     (Event)
│   ├── repository/ (EventRepository)
│   └── service/    (EventService)
├── exception/
│   ├── BadRequestException.java
│   ├── ConflictException.java
│   ├── ForbiddenException.java
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── UnauthorizedException.java
├── notification/
│   ├── controller/ (NotificationController)
│   ├── dto/        (NotificationResponse)
│   ├── entity/     (Notification)
│   ├── repository/ (NotificationRepository)
│   └── service/    (NotificationService)
├── organization/
│   ├── controller/ (OrganizationController)
│   ├── dto/        (OrganizationRegisterRequest, OrganizationUpdateRequest, OrganizationRejectRequest, OrganizationResponse)
│   ├── entity/     (Organization)
│   ├── repository/ (OrganizationRepository)
│   └── service/    (OrganizationService)
├── organizer/
│   ├── controller/ (OrganizerController)
│   ├── dto/        (OrganizerApplyRequest, OrganizerRejectRequest, OrganizerResponse, OrganizerVerificationResponse)
│   ├── entity/     (Organizer)
│   ├── repository/ (OrganizerRepository)
│   └── service/    (OrganizerService)
├── registration/
│   ├── controller/ (EventRegistrationController)
│   ├── dto/        (RegistrationResponse)
│   ├── entity/     (EventRegistration)
│   ├── repository/ (EventRegistrationRepository)
│   └── service/    (EventRegistrationService)
├── report/
│   ├── controller/ (ReportController)
│   ├── dto/        (ReportCreateRequest, ReportResponse)
│   ├── entity/     (Report)
│   ├── repository/ (ReportRepository)
│   └── service/    (ReportService)
├── security/
│   ├── CurrentUser.java
│   ├── JwtAuthenticationInterceptor.java
│   ├── JwtUtil.java
│   ├── PasswordUtil.java
│   └── RequireRoles.java
├── services/
│   ├── controller/ (ServiceCategoryController)
│   ├── dto/        (ServiceCategoryRequest, ServiceCategoryResponse)
│   ├── entity/     (ServiceCategory)
│   ├── repository/ (ServiceCategoryRepository)
│   └── service/    (ServiceCategoryService)
├── user/
│   ├── controller/ (UserController)
│   ├── dto/        (UserRegisterRequest, UserUpdateRequest, ChangePasswordRequest, UserResponse)
│   ├── entity/     (User)
│   ├── repository/ (UserRepository)
│   └── service/    (UserService)
├── verification/
│   ├── entity/     (OrganizerVerification)
│   └── repository/ (OrganizerVerificationRepository)
└── volunteer/
    ├── controller/ (VolunteerController)
    ├── dto/        (VolunteerApplyRequest, VolunteerResponse)
    ├── entity/     (Volunteer)
    ├── repository/ (VolunteerRepository)
    └── service/    (VolunteerService)
```

---

## 4. Role-Based Access Control (RBAC)

The system enforces three primary roles:

| Role | Scope & Permissions |
|---|---|
| **ADMIN** | Full administrative governance over all organizations, organizers, events, users, categories, reports, and system statistics. |
| **USER** | Browse approved events, manage personal profile, view registrations, volunteer for events, submit reports, and receive notifications. |
| **ORGANIZER** | Create and manage own events, review event attendees, and manage volunteer applications. Individual organizers seamlessly retain all `USER` permissions. |

---

## 5. Default Credentials & Initial Data

The system automatically initializes default test data on startup via `DataInitializer`:

### Default Admin
- **Email**: `admin@example.com`
- **Password**: `Admin@123`
- **Role**: `ADMIN`

### Pre-configured Users
| Name | Email | Password | Role |
|---|---|---|---|
| Rahul Sharma | `rahul.sharma@example.com` | `Password@123` | USER |
| Priya Patel | `priya.patel@example.com` | `Password@123` | USER |
| Amit Verma | `amit.verma@example.com` | `Password@123` | USER |
| Sneha Reddy | `sneha.reddy@example.com` | `Password@123` | ORGANIZER (Individual) |
| Karan Mehta | `karan.mehta@example.com` | `Password@123` | ORGANIZER (Individual) |
| Ananya Das | `ananya.das@example.com` | `Password@123` | USER (Pending Organizer) |

### Pre-configured Organizations
| Organization Name | Email | Password | Verification Status |
|---|---|---|---|
| TechCorp Innovations | `contact@techcorp.example.com` | `Password@123` | APPROVED |
| Harmony Arts & Culture | `info@harmonyarts.example.com` | `Password@123` | APPROVED |
| NextGen Sports Academy | `admin@nextgensports.example.com` | `Password@123` | PENDING |

---

## 6. How to Run the Application

### Prerequisites
- JDK 17 or higher
- Maven 3.8+

### Execution Options

#### Option A: Standard Maven Run
```bash
cd gatherly
mvn clean compile
mvn spring-boot:run
```

#### Option B: Standalone Java Execution (Zero-Download Mode)
```bash
cd gatherly
mvn compile
java -cp "target/classes;C:\Users\jammu\.m2\repository\*" com.tcs.gatherly.GatherlyApplication
```

The server starts on port `8080`.

---

## 7. Complete API Reference

All requests and responses use a standardized JSON envelope:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2026-11-17T23:00:00"
}
```

### 1. Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/login` | Public | Authenticate Admin, User, or Organization. Returns JWT Bearer token. |

### 2. User Module (`/api/users`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/users/register` | Public | Register a new user account. |
| `GET` | `/api/users/me` | USER, ORGANIZER | Retrieve currently logged-in user profile. |
| `PUT` | `/api/users/me` | USER, ORGANIZER | Update personal profile details. |
| `PATCH` | `/api/users/me/password` | USER, ORGANIZER | Change current password. |
| `GET` | `/api/users/{id}` | Self / ADMIN | Get user details by ID. |
| `GET` | `/api/users` | ADMIN | Get all registered users. |
| `DELETE`| `/api/users/{id}` | ADMIN | Deactivate or delete user account. |
| `GET` | `/api/users/me/registrations` | USER, ORGANIZER | List personal event registrations. |
| `GET` | `/api/users/me/volunteers` | USER, ORGANIZER | List personal volunteer applications. |
| `GET` | `/api/users/me/notifications` | USER, ORGANIZER | List personal notifications. |
| `PATCH` | `/api/users/me/notifications/{id}/read`| USER, ORGANIZER | Mark notification as read. |
| `PATCH` | `/api/users/me/notifications/read-all` | USER, ORGANIZER | Mark all notifications as read. |
| `GET` | `/api/users/me/notifications/unread-count`| USER, ORGANIZER | Get unread notification count. |

### 3. Organization Module (`/api/organizations`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/organizations` | Public | Register a new organization (PENDING). |
| `GET` | `/api/organizations/me` | ORGANIZER | Get authenticated organization profile. |
| `PUT` | `/api/organizations/me` | ORGANIZER | Update organization details. |
| `GET` | `/api/organizations/{id}` | Public | View organization details by ID. |
| `GET` | `/api/organizations` | ADMIN | List all organizations. |
| `GET` | `/api/organizations/pending` | ADMIN | List organizations awaiting verification. |
| `PATCH` | `/api/organizations/{id}/approve` | ADMIN | Approve organization (activates organizer account). |
| `PATCH` | `/api/organizations/{id}/reject` | ADMIN | Reject organization application with remarks. |
| `PATCH` | `/api/organizations/{id}/suspend` | ADMIN | Suspend organization account. |
| `DELETE`| `/api/organizations/{id}` | ADMIN | **Delete Organization**: Cancels future events, notifies registered users, preserves historical registrations. |
| `GET` | `/api/organizations/{id}/events` | Public | List approved events for an organization. |
| `GET` | `/api/organizations/me/events` | ORGANIZER | List all events of currently logged-in organization. |

### 4. Individual Organizer Module (`/api/organizers`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/organizers/apply` | USER | Submit application to become an individual organizer. |
| `GET` | `/api/organizers/me` | ORGANIZER | Get current organizer profile. |
| `GET` | `/api/organizers/me/status` | USER, ORGANIZER | Check organizer verification status. |
| `GET` | `/api/organizers` | ADMIN | List all organizers. |
| `GET` | `/api/organizers/pending` | ADMIN | List pending organizer applications. |
| `PATCH` | `/api/organizers/{id}/approve` | ADMIN | Approve application, update role to ORGANIZER. |
| `PATCH` | `/api/organizers/{id}/reject` | ADMIN | Reject organizer application with remarks. |
| `GET` | `/api/organizers/{id}/events` | Public | List events created by an organizer. |
| `DELETE`| `/api/organizers/me` | ORGANIZER | Request deactivation (cancels future events, notifies users). |

### 5. Event Module (`/api/events`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/events` | ORGANIZER | Create a new event (starts in PENDING status). |
| `GET` | `/api/events` | Public | List all APPROVED events. |
| `GET` | `/api/events/search` | Public | Filter events (keyword, location, categoryId, isPaid, dates). |
| `GET` | `/api/events/upcoming` | Public | List upcoming approved events. |
| `GET` | `/api/events/featured` | Public | Get featured upcoming events. |
| `GET` | `/api/events/location` | Public | Filter events by location. |
| `GET` | `/api/events/category/{serviceId}` | Public | Filter events by category. |
| `GET` | `/api/events/{id}` | Public/Owner | View event details (unapproved events visible to owner/admin). |
| `PUT` | `/api/events/{id}` | ORGANIZER | Update own event. |
| `DELETE`| `/api/events/{id}` | ORGANIZER, ADMIN | Cancel event, notify all registered attendees. |
| `PATCH` | `/api/events/{id}/cancel` | ORGANIZER, ADMIN | Cancel event, notify all registered attendees. |
| `GET` | `/api/events/{id}/registrations` | ORGANIZER, ADMIN | View event registrations. |
| `GET` | `/api/events/{id}/available-seats` | Public | Get remaining available seats. |
| `GET` | `/api/events/{id}/status` | Public | Check event status. |

### 6. Admin Event Management (`/api/admin/events`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/events` | ADMIN | List all events across all statuses. |
| `GET` | `/api/admin/events/pending` | ADMIN | List events awaiting approval. |
| `GET` | `/api/admin/events/{id}` | ADMIN | Get full event details. |
| `PATCH` | `/api/admin/events/{id}/approve` | ADMIN | Approve event (makes it publicly visible, notifies organizer). |
| `PATCH` | `/api/admin/events/{id}/reject` | ADMIN | Reject event with reason (notifies organizer). |
| `PATCH` | `/api/admin/events/{id}/cancel` | ADMIN | Cancel event (notifies attendees). |
| `DELETE`| `/api/admin/events/{id}` | ADMIN | Deactivate or cancel event. |
| `GET` | `/api/admin/events/statistics` | ADMIN | Get breakdown of event metrics. |

### 7. Event Registrations (`/api/registrations`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/registrations/events/{eventId}` | USER, ORGANIZER | Register for an event (verifies capacity, deadline, status). |
| `GET` | `/api/registrations/me` | USER, ORGANIZER | View personal registrations. |
| `GET` | `/api/registrations/{id}` | Self / ADMIN | Get registration details. |
| `DELETE`| `/api/registrations/{id}` | USER, ORGANIZER | Cancel personal registration (preserves record as CANCELLED). |
| `GET` | `/api/registrations/events/{eventId}` | ORGANIZER, ADMIN | List registrations for an event. |
| `GET` | `/api/registrations/events/{eventId}/count` | Public | Get count of active registrations. |
| `GET` | `/api/registrations/events/{eventId}/users` | ORGANIZER, ADMIN | Get registered attendee user profiles. |

### 8. Volunteer Applications (`/api/volunteers`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/volunteers/events/{eventId}/apply` | USER, ORGANIZER | Apply to volunteer for an event. |
| `GET` | `/api/volunteers/me` | USER, ORGANIZER | View personal volunteer applications. |
| `GET` | `/api/volunteers/{id}` | Self/Owner/ADMIN | View volunteer application details. |
| `GET` | `/api/volunteers/events/{eventId}` | ORGANIZER, ADMIN | View volunteers for an event. |
| `PATCH` | `/api/volunteers/{id}/approve` | ORGANIZER, ADMIN | Approve volunteer application. |
| `PATCH` | `/api/volunteers/{id}/reject` | ORGANIZER, ADMIN | Reject volunteer application. |
| `PATCH` | `/api/volunteers/{id}/cancel` | USER, ORGANIZER | Cancel personal volunteer application. |
| `PATCH` | `/api/volunteers/{id}/complete` | ORGANIZER, ADMIN | Mark volunteer service as completed. |

### 9. Content Moderation / Reports (`/api/reports`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/reports` | USER, ORGANIZER | Submit a report about inappropriate content or venue issues. |
| `GET` | `/api/reports/me` | USER, ORGANIZER | View submitted reports. |
| `GET` | `/api/reports` | ADMIN | View all submitted reports. |
| `GET` | `/api/reports/pending` | ADMIN | View reports awaiting review. |
| `GET` | `/api/reports/{id}` | Self / ADMIN | View report details. |
| `PATCH` | `/api/reports/{id}/review` | ADMIN | Mark report as reviewed. |
| `PATCH` | `/api/reports/{id}/resolve` | ADMIN | Mark report as resolved. |
| `PATCH` | `/api/reports/{id}/reject` | ADMIN | Mark report as rejected. |
| `DELETE`| `/api/reports/{id}` | ADMIN | Delete report. |

### 10. Service / Category Management (`/api/services`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/services` | Public | List all event categories. |
| `GET` | `/api/services/{id}` | Public | Get category details. |
| `POST` | `/api/services` | ADMIN | Create new event category. |
| `PUT` | `/api/services/{id}` | ADMIN | Update category name or description. |
| `DELETE`| `/api/services/{id}` | ADMIN | Delete category (blocked if active events exist). |
| `GET` | `/api/services/{id}/events` | Public | List approved events in this category. |

### 11. Notification Management (`/api/notifications`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/notifications/me` | USER, ORGANIZER | Get personal notifications (latest first). |
| `GET` | `/api/notifications/me/unread` | USER, ORGANIZER | Get unread notifications. |
| `PATCH` | `/api/notifications/{id}/read` | USER, ORGANIZER | Mark notification as read. |
| `PATCH` | `/api/notifications/read-all` | USER, ORGANIZER | Mark all personal notifications as read. |
| `GET` | `/api/notifications/unread-count` | USER, ORGANIZER | Get total unread count. |

### 12. Admin Dashboard & Analytics (`/api/admin`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/dashboard` | ADMIN | Get platform summary metrics. |
| `GET` | `/api/admin/users` | ADMIN | List all registered users. |
| `GET` | `/api/admin/organizations` | ADMIN | List all organizations. |
| `GET` | `/api/admin/events` | ADMIN | List all events. |
| `GET` | `/api/admin/organizers` | ADMIN | List all organizers. |
| `GET` | `/api/admin/reports` | ADMIN | List all reports. |
| `GET` | `/api/admin/recent-activities` | ADMIN | List recent platform audit events. |
| `GET` | `/api/admin/statistics` | ADMIN | Full system and event statistics. |

---

## 8. Sample Workflows

### Workflow 1: User Registration & Event Booking
1. **Register**: `POST /api/users/register` with name, email, password, address.
2. **Login**: `POST /api/auth/login` to obtain JWT accessToken.
3. **Discover Events**: `GET /api/events` or `GET /api/events/search?keyword=Tech`.
4. **Register for Event**: `POST /api/registrations/events/501` with `Authorization: Bearer <token>`.
5. **View Ticket / Registration**: `GET /api/users/me/registrations`.

### Workflow 2: Organization Registration & Event Publication
1. **Organization Registration**: `POST /api/organizations` (status = PENDING).
2. **Admin Verification**: Admin calls `PATCH /api/organizations/{id}/approve`.
3. **Organizer Created**: An active `Organizer` record of type `ORGANIZATION` is created automatically.
4. **Create Event**: Organization calls `POST /api/events` (status = PENDING).
5. **Admin Approval**: Admin calls `PATCH /api/admin/events/{id}/approve` -> Event goes live.

### Workflow 3: Organization Deletion & Automatic Cascading Event Cancellation
1. Admin executes `DELETE /api/organizations/{orgId}`.
2. System locates the organization and its associated `Organizer` record.
3. Finds all upcoming events created by that organizer that are not completed.
4. Transitions each event's status to `CANCELLED`.
5. Finds all active registrations (`REGISTERED`) for those cancelled events.
6. **Preserves Registration History**: No registrations are deleted.
7. Automatically generates `EVENT_CANCELLED` notifications for each registered user.
8. Deactivates organizer account and sets organization status to `DELETED`.
9. Registered users see the cancellation reason in `GET /api/users/me/notifications`.
