package com.tcs.report.controller;

import com.tcs.common.ApiResponse;
import com.tcs.report.dto.ReportCreateRequest;
import com.tcs.report.dto.ReportResponse;
import com.tcs.report.dto.ReportStatusRequest;
import com.tcs.report.service.ReportService;
import com.tcs.common.Role;
import com.tcs.security.RequireRoles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam("description") String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "event_id", required = false) Long eventId,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        ReportCreateRequest req = new ReportCreateRequest();
        req.setSubject(subject);
        req.setDescription(description);
        req.setCategory(category);
        req.setEvent_id(eventId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Your report has been submitted", reportService.createReport(req, image)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ReportResponse>> createReportJson(@RequestBody ReportCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Your report has been submitted", reportService.createReport(req, null)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getMyReports() {
        return ResponseEntity.ok(ApiResponse.ok("My reports", reportService.getMyReports()));
    }

    @GetMapping
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getAllReports() {
        return ResponseEntity.ok(ApiResponse.ok("Reports", reportService.getAllReports()));
    }

    @PutMapping("/{id}/status")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<ReportResponse>> updateStatus(@PathVariable Long id,
                                                                   @RequestBody ReportStatusRequest req) {
        String reason = req.getResolution() != null ? req.getResolution() : req.getReason();
        return ResponseEntity.ok(ApiResponse.ok("Report status updated",
                reportService.updateStatus(id, req.getStatus(), reason)));
    }

    @PutMapping("/{id}/solve")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<ReportResponse>> solveReport(@PathVariable Long id,
                                                                   @RequestBody ReportStatusRequest req) {
        String resolution = req.getResolution() != null ? req.getResolution() : req.getReason();
        return ResponseEntity.ok(ApiResponse.ok("Report solved",
                reportService.solveReport(id, resolution)));
    }

    @PutMapping("/{id}/cancel")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<ReportResponse>> cancelReport(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Report cancelled",
                reportService.cancelReport(id)));
    }

    @PostMapping("/{id}/cancel-event")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<ReportResponse>> cancelReportedEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Report cancelled",
                reportService.cancelReport(id)));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        byte[] data = reportService.getImageData(id);
        if (data == null || data.length == 0) return ResponseEntity.notFound().build();
        String mime = reportService.getImageMimeType(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mime != null ? mime : "image/jpeg")
                .body(data);
    }
}
