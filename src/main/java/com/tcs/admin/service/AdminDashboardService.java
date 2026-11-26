package com.tcs.admin.service;

import com.tcs.admin.dto.DashboardStatsResponse;
import com.tcs.admin.dto.EventStatsResponse;
import com.tcs.admin.entity.ActivityLog;
import com.tcs.admin.repository.ActivityLogRepository;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.eventregistration.repository.EventRegistrationRepository;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizerverification.repository.OrganizerVerificationRepository;
import com.tcs.report.repository.ReportRepository;
import com.tcs.user.repository.UserRepository;
import com.tcs.volunteer.repository.VolunteerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final OrganizerVerificationRepository verificationRepository;
    private final ReportRepository reportRepository;
    private final ActivityLogRepository activityLogRepository;
    private final VolunteerRepository volunteerRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 OrganizationRepository organizationRepository,
                                 EventRepository eventRepository,
                                 EventRegistrationRepository registrationRepository,
                                 OrganizerVerificationRepository verificationRepository,
                                 ReportRepository reportRepository,
                                 ActivityLogRepository activityLogRepository,
                                 VolunteerRepository volunteerRepository) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.verificationRepository = verificationRepository;
        this.reportRepository = reportRepository;
        this.activityLogRepository = activityLogRepository;
        this.volunteerRepository = volunteerRepository;
    }

    public DashboardStatsResponse getDashboardStats() {
        DashboardStatsResponse stats = new DashboardStatsResponse();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalOrganizations(organizationRepository.count());
        stats.setPendingOrganizations(organizationRepository.findAllByStatus("PENDING").size());
        stats.setTotalEvents(eventRepository.count());
        stats.setPendingEvents(eventRepository.findAllByStatus("PENDING").size());
        stats.setTotalRegistrations(registrationRepository.count());
        stats.setPendingVerifications(verificationRepository.findByVerificationStatus("PENDING").size());
        stats.setTotalReports(reportRepository.count());
        return stats;
    }

    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findAll();
    }

    public void logActivity(String action, String actor, String details) {
        activityLogRepository.save(new ActivityLog(action, actor, details));
    }

    public List<EventStatsResponse> getEventStats() {
        return eventRepository.findAll().stream().map(event -> {
            EventStatsResponse stats = new EventStatsResponse();
            stats.setEventId(event.getId());
            stats.setEventTitle(event.getTitle());
            stats.setCapacity(event.getCapacity() != null ? event.getCapacity() : 0);
            stats.setTotalRegistrations((int) registrationRepository.countByEventId(event.getId()));
            stats.setTotalVolunteers(volunteerRepository.findByEventId(event.getId()).size());
            return stats;
        }).collect(Collectors.toList());
    }

    public Event findEvent(Long id) {
        return eventRepository.findById(id).orElse(null);
    }
}
