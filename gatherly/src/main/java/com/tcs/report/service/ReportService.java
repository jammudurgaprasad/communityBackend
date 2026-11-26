package com.tcs.report.service;

import com.tcs.common.Status.ReportStatus;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.report.dto.ReportCreateRequest;
import com.tcs.report.dto.ReportResponse;
import com.tcs.report.entity.Report;
import com.tcs.report.exception.ReportNotFoundException;
import com.tcs.report.repository.ReportRepository;
import com.tcs.security.CurrentUser;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public ReportService(ReportRepository reportRepository, UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    public ReportResponse createReport(ReportCreateRequest req) {
        Long userId = CurrentUser.getId();
        if (userId == null) throw new BadRequestException("User must be logged in to submit a report");

        Report r = new Report(null, userId, req.getDescription(), req.getImageUrl());
        Report saved = reportRepository.save(r);
        return toResponse(saved);
    }

    public List<ReportResponse> getMyReports(Long userId) {
        return reportRepository.findByUserId(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ReportResponse> getAllReports() {
        return reportRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReportResponse updateReportStatus(Long id, String status) {
        Report r = reportRepository.findById(id)
                .orElseThrow(() -> new ReportNotFoundException("Report not found: " + id));
        r.setReportStatus(status);
        return toResponse(reportRepository.save(r));
    }

    public void updateImageData(Long id, byte[] data, String mimeType) {
        Report r = reportRepository.findById(id)
                .orElseThrow(() -> new ReportNotFoundException("Report not found: " + id));
        r.setImageData(data);
        r.setImageMimeType(mimeType != null ? mimeType : "image/jpeg");
        r.setImageUrl("/api/reports/" + id + "/image");
        reportRepository.save(r);
    }

    public Report getRaw(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ReportNotFoundException("Report not found: " + id));
    }

    public ReportResponse toResponse(Report r) {
        ReportResponse resp = new ReportResponse();
        resp.setId(r.getId());
        resp.setUserId(r.getUserId());
        resp.setDescription(r.getDescription());
        resp.setImageUrl(r.getImageUrl() != null ? r.getImageUrl() : (r.getImageData() != null ? "/api/reports/" + r.getId() + "/image" : ""));
        resp.setReportStatus(r.getReportStatus());
        resp.setCreatedAt(r.getCreatedAt());

        User u = userRepository.findById(r.getUserId()).orElse(null);
        if (u != null) {
            resp.setUserName(u.getFirstName() + " " + u.getLastName());
            resp.setUserEmail(u.getEmailId());
        }
        return resp;
    }
}
