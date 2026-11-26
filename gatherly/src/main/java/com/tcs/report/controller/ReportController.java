package com.tcs.report.controller;

import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.report.dto.ReportCreateRequest;
import com.tcs.report.dto.ReportResponse;
import com.tcs.report.entity.Report;
import com.tcs.report.service.ReportService;
import com.tcs.security.CurrentUser;
import com.tcs.security.RequireRoles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(@RequestBody ReportCreateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Report submitted successfully", service.createReport(req)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getMyReports() {
        Long userId = CurrentUser.getId();
        if (userId == null) return ResponseEntity.ok(ApiResponse.ok("No session", List.of()));
        return ResponseEntity.ok(ApiResponse.ok("Reports retrieved", service.getMyReports(userId)));
    }

    @GetMapping
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getAllReports() {
        return ResponseEntity.ok(ApiResponse.ok("All reports", service.getAllReports()));
    }

    @PutMapping("/{id}/status")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<ReportResponse>> updateStatus(@PathVariable Long id, @RequestParam("status") String status) {
        return ResponseEntity.ok(ApiResponse.ok("Report status updated", service.updateReportStatus(id, status)));
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        service.updateImageData(id, file.getBytes(), file.getContentType());
        return ResponseEntity.ok(ApiResponse.ok("Image uploaded directly to database", "/api/reports/" + id + "/image"));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        Report r = service.getRaw(id);
        if (r.getImageData() == null) return ResponseEntity.notFound().build();
        String mime = r.getImageMimeType() != null ? r.getImageMimeType() : "image/jpeg";
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, mime).body(r.getImageData());
    }
}
