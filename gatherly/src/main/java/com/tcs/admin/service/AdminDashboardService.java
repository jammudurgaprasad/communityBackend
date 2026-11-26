package com.tcs.admin.service;

import com.tcs.admin.dto.DashboardStatsResponse;
import com.tcs.admin.dto.EventStatsResponse;
import com.tcs.admin.entity.ActivityLog;
import com.tcs.admin.repository.ActivityLogRepository;
import com.tcs.admin.repository.AdminRepository;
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
        DashboardStatsResponse s = new DashboardStatsResponse();
        s.setTotalUsers(userRepository.count());
        s.setTotalOrganizations(organizationRepository.count());
        s.setPendingOrganizations(organizationRepository.findByVerificationStatus("PENDING").size());
        s.setTotalEvents(eventRepository.count());
        s.setPendingEvents(eventRepository.findByEventStatus("PENDING").size());
        s.setTotalRegistrations(registrationRepository.count());
        s.setPendingVerifications(verificationRepository.findByVerificationStatus("PENDING").size());
        s.setTotalReports(reportRepository.count());
        return s;
    }

    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findAll();
    }

    public void logActivity(String action, String actor, String details) {
        activityLogRepository.save(new ActivityLog(null, action, actor, details));
    }

    public List<EventStatsResponse> getEventStats() {
        return eventRepository.findAll().stream().map(e -> {
            EventStatsResponse es = new EventStatsResponse();
            es.setEventId(e.getId());
            es.setEventTitle(e.getTitle());
            es.setCapacity(e.getCapacity() != null ? e.getCapacity() : 0);
            es.setTotalRegistrations(registrationRepository.findByEventId(e.getId()).size());
            es.setTotalVolunteers(volunteerRepository.findByEventId(e.getId()).size());
            return es;
        }).collect(Collectors.toList());
    }
}
