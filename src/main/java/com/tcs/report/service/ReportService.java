package com.tcs.report.service;

import com.tcs.common.Role;
import com.tcs.event.entity.Event;
import com.tcs.event.repository.EventRepository;
import com.tcs.event.service.EventService;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.exception.exception.UnauthorizedException;
import com.tcs.notification.service.NotificationService;
import com.tcs.report.dto.ReportCreateRequest;
import com.tcs.report.dto.ReportResponse;
import com.tcs.report.entity.Report;
import com.tcs.report.exception.ReportNotFoundException;
import com.tcs.report.repository.ReportRepository;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final EventService eventService;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository,
                         EventService eventService, EventRepository eventRepository,
                         NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.eventService = eventService;
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
    }

    public ReportResponse createReport(ReportCreateRequest req, MultipartFile image) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new UnauthorizedException("Please sign in to submit a report");
        if (req.getDescription() == null || req.getDescription().isBlank()) {
            throw new BadRequestException("Please describe the issue before submitting");
        }
        Event linkedEvent = null;
        if (req.getEvent_id() != null) {
            // Throws when the linked event does not exist, so reports always
            // point at a real event that the admin can review and cancel.
            linkedEvent = eventService.find(req.getEvent_id());
            if (reportRepository.existsForEventAndUser(req.getEvent_id(), userId)) {
                throw new ConflictException("You have already submitted a report for this event");
            }
        }

        Report report = new Report();
        report.setSubmittedBy(userId);
        report.setEventId(req.getEvent_id());
        report.setDescription(req.getDescription().trim());
        report.setCategory(req.getCategory() != null ? req.getCategory() : "Event");
        report.setSubject(req.getSubject() != null && !req.getSubject().isBlank() ? req.getSubject()
                : (linkedEvent != null ? "Issue report for " + linkedEvent.getTitle() : "Community issue report"));
        report.setReportStatus("OPEN");
        if (image != null && !image.isEmpty()) {
            if (image.getSize() > 5L * 1024 * 1024) throw new BadRequestException("Report image must be 5 MB or smaller");
            try {
                report.setImageData(image.getBytes());
                report.setImageMimeType(image.getContentType());
            } catch (IOException e) {
                throw new BadRequestException("Could not read the uploaded image");
            }
        }
        Report saved = reportRepository.save(report);
        notifyAdmins("Event reported",
                "A new report was submitted: " + saved.getSubject() + (saved.getEventId() != null ? " (Event #" + saved.getEventId() + ")" : ""),
                "EVENT_REPORTED", "/admin/reports");
        return toResponse(saved);
    }

    public List<ReportResponse> getMyReports() {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new UnauthorizedException("Please sign in to continue");
        return reportRepository.findBySubmittedBy(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ReportResponse> getAllReports() {
        requireAdmin();
        return reportRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReportResponse updateStatus(Long id, String status, String reason) {
        requireAdmin();
        Report report = find(id);
        if (status == null || status.isBlank()) throw new BadRequestException("A status is required");
        String normalized = status.toUpperCase();
        report.setReportStatus(normalized);
        if (reason != null && !reason.isBlank()) {
            report.setResolution(reason.trim());
        }
        Report saved = reportRepository.save(report);
        if ("SOLVED".equals(normalized) && saved.getSubmittedBy() != null) {
            notificationService.sendNotification(saved.getSubmittedBy(), "Report solved",
                    "Your report '" + safe(saved.getSubject()) + "' was solved. Resolution: " + safe(saved.getResolution()),
                    "REPORT_SOLVED", "/citizen/reports");
        }
        return toResponse(saved);
    }

    public ReportResponse solveReport(Long id, String resolution) {
        requireAdmin();
        Report report = find(id);
        if (resolution == null || resolution.isBlank()) {
            throw new BadRequestException("Resolution description is required");
        }
        report.setReportStatus("SOLVED");
        report.setResolution(resolution.trim());
        Report saved = reportRepository.save(report);
        if (saved.getSubmittedBy() != null) {
            notificationService.sendNotification(saved.getSubmittedBy(), "Report solved",
                    "Your report '" + safe(saved.getSubject()) + "' has been solved. Resolution: " + saved.getResolution(),
                    "REPORT_SOLVED", "/citizen/reports");
        }
        return toResponse(saved);
    }

    public ReportResponse cancelReport(Long id) {
        requireAdmin();
        Report report = find(id);
        report.setReportStatus("CANCELLED");
        Report saved = reportRepository.save(report);
        return toResponse(saved);
    }

    public byte[] getImageData(Long id) {
        return find(id).getImageData();
    }

    public String getImageMimeType(Long id) {
        return find(id).getImageMimeType();
    }

    public Report find(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ReportNotFoundException("Report not found with id: " + id));
    }

    private void requireAdmin() {
        if (!Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole())) {
            throw new UnauthorizedException("Administrator access is required");
        }
    }

    public ReportResponse toResponse(Report report) {
        ReportResponse response = new ReportResponse();
        response.setId(report.getId());
        response.setSubject(report.getSubject());
        response.setDescription(report.getDescription());
        response.setCategory(report.getCategory());
        response.setStatus(report.getReportStatus());
        response.setSubmitted_by_id(report.getSubmittedBy());
        response.setEvent_id(report.getEventId());
        if (report.getEventId() != null) {
            eventRepository.findById(report.getEventId()).ifPresent(event -> {
                response.setEvent_title(event.getTitle());
                response.setEvent_status(event.getEventStatus());
            });
        }
        response.setResolution(report.getResolution());
        response.setCreated_at(report.getCreatedAt());
        response.setUpdated_at(report.getUpdatedAt());
        if (report.getImageData() != null && report.getImageData().length > 0) {
            response.setImage_url("/api/reports/" + report.getId() + "/image");
        }
        if (report.getSubmittedBy() != null) {
            userRepository.findById(report.getSubmittedBy()).ifPresent(user ->
                    response.setSubmitted_by(fullName(user)));
        }
        return response;
    }

    private String fullName(User user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                (user.getLastName() == null ? "" : user.getLastName())).trim();
        return name.isEmpty() ? user.getEmailId() : name;
    }

    private void notifyAdmins(String title, String message, String type) {
        notifyAdmins(title, message, type, null);
    }

    private void notifyAdmins(String title, String message, String type, String link) {
        for (User user : userRepository.findAll()) {
            if (Role.ADMIN.equalsIgnoreCase(user.getRole())) {
                notificationService.sendNotification(user.getId(), title, message, type, link);
            }
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
