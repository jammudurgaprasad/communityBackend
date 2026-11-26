package com.tcs.organizerverification.controller;

import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.organizerverification.dto.VerificationActionRequest;
import com.tcs.organizerverification.dto.VerificationApplyRequest;
import com.tcs.organizerverification.dto.VerificationResponse;
import com.tcs.organizerverification.entity.OrganizerVerification;
import com.tcs.organizerverification.service.OrganizerVerificationService;
import com.tcs.security.RequireRoles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/organizer-verifications")
public class OrganizerVerificationController {

    private final OrganizerVerificationService service;

    public OrganizerVerificationController(OrganizerVerificationService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<VerificationResponse>> getMyApplication() {
        return ResponseEntity.ok(ApiResponse.ok("My organizer application", service.getMyApplication()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<VerificationResponse>> apply(
            @RequestParam(value = "organization_name", required = false) String organizationName,
            @RequestParam(value = "organization_description", required = false) String organizationDescription,
            @RequestParam(value = "organization_type", required = false) String organizationType,
            @RequestParam(value = "contact_email", required = false) String contactEmail,
            @RequestParam(value = "contact_phone", required = false) String contactPhone,
            @RequestParam(value = "website_url", required = false) String websiteUrl,
            @RequestParam(value = "remarks", required = false) String remarks,
            @RequestParam(value = "consent", required = false) Boolean consent,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents) {
        VerificationApplyRequest req = new VerificationApplyRequest();
        req.setOrganization_name(organizationName);
        req.setOrganization_description(organizationDescription);
        req.setOrganization_type(organizationType);
        req.setContact_email(contactEmail);
        req.setContact_phone(contactPhone);
        req.setWebsite_url(websiteUrl);
        req.setRemarks(remarks);
        req.setConsent(consent);
        MultipartFile supportingDoc = (documents != null && !documents.isEmpty()) ? documents.get(0) : null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Organizer application submitted for review", service.apply(req, supportingDoc)));
    }

    @GetMapping("/{id}/supporting-doc")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<byte[]> getSupportingDoc(@PathVariable Long id) {
        OrganizerVerification verification = service.getVerificationDocument(id);
        if (verification.getSupportingDoc() == null || verification.getSupportingDoc().length == 0) {
            return ResponseEntity.notFound().build();
        }
        String mime = verification.getSupportingDocMimeType() != null ? verification.getSupportingDocMimeType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String name = verification.getSupportingDocName() != null ? verification.getSupportingDocName() : "supporting-document";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(mime))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + name.replace("\"", "") + "\"")
                .body(verification.getSupportingDoc());
    }

    @GetMapping
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<List<VerificationResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("All organizer applications", service.getAllVerifications()));
    }

    @GetMapping("/pending")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<List<VerificationResponse>>> getPending() {
        return ResponseEntity.ok(ApiResponse.ok("Pending organizer applications", service.getPendingVerifications()));
    }

    @PostMapping("/{id}/approve")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<VerificationResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Organizer application approved. The user can now list events.", service.approveVerification(id)));
    }

    @PostMapping("/{id}/reject")
    @RequireRoles(Role.ADMIN)
    public ResponseEntity<ApiResponse<VerificationResponse>> reject(
            @PathVariable Long id, @RequestBody(required = false) VerificationActionRequest req) {
        String reason = "Application did not meet the verification requirements";
        if (req != null) {
            if (req.getReason() != null) reason = req.getReason();
            else if (req.getRemarks() != null) reason = req.getRemarks();
        }
        return ResponseEntity.ok(ApiResponse.ok("Organizer application rejected",
                service.rejectVerification(id, reason)));
    }
}
